package com.aigamer.app

import android.app.Service
import android.content.Context
import android.content.Intent
import android.content.pm.ServiceInfo
import android.graphics.Bitmap
import android.graphics.PixelFormat
import android.hardware.display.DisplayManager
import android.hardware.display.VirtualDisplay
import android.media.ImageReader
import android.media.projection.MediaProjection
import android.media.projection.MediaProjectionManager
import android.os.Build
import android.os.Handler
import android.os.HandlerThread
import android.os.IBinder
import android.util.DisplayMetrics
import android.view.WindowManager

/**
 * Capture d'écran (MediaProjection) pour l'apprentissage local.
 * Les images sont transmises à LearningRecorder, qui les sauvegarde
 * uniquement si une session d'apprentissage est en cours.
 * La capture s'arrête dès que Safety n'est plus ARMÉ ou que
 * l'apprentissage est arrêté (appel à stop()).
 */
class CaptureService : Service() {

    companion object {
        const val ACTION_START = "com.aigamer.app.CAPTURE_START"
        const val ACTION_STOP = "com.aigamer.app.CAPTURE_STOP"
        const val EXTRA_RESULT_CODE = "result_code"
        const val EXTRA_RESULT_DATA = "result_data"

        @Volatile
        var isCapturing: Boolean = false
            private set

        fun start(context: Context, resultCode: Int, data: Intent) {
            val intent = Intent(context, CaptureService::class.java).apply {
                action = ACTION_START
                putExtra(EXTRA_RESULT_CODE, resultCode)
                putExtra(EXTRA_RESULT_DATA, data)
            }
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                context.startForegroundService(intent)
            } else {
                context.startService(intent)
            }
        }

        fun stop(context: Context) {
            val intent = Intent(context, CaptureService::class.java).apply {
                action = ACTION_STOP
            }
            context.startService(intent)
        }
    }

    private var mediaProjection: MediaProjection? = null
    private var virtualDisplay: VirtualDisplay? = null
    private var imageReader: ImageReader? = null
    private var captureThread: HandlerThread? = null

    /**
     * Callback obligatoire sur Android 14 : il faut l'enregistrer
     * avant createVirtualDisplay, sinon la capture lève
     * « Must register a callback before starting capture ».
     * onStop est appelé quand l'utilisateur coupe le partage depuis
     * la barre de notification (ou quand le système coupe la
     * projection) : on arrête proprement la capture.
     */
    private val projectionCallback = object : MediaProjection.Callback() {
        override fun onStop() {
            stopCapture()
        }
    }

    private val safetyListener = Safety.Listener { armed ->
        if (!armed) stopCapture()
    }

    override fun onCreate() {
        super.onCreate()
        Safety.addListener(safetyListener)
    }

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        when (intent?.action) {
            ACTION_STOP -> {
                stopCapture()
                stopSelf()
            }
            ACTION_START -> {
                val resultCode = intent.getIntExtra(EXTRA_RESULT_CODE, 0)
                val data = intent.getParcelableExtra<Intent>(EXTRA_RESULT_DATA)
                if (resultCode != 0 && data != null) {
                    // Ordre imposé par Android 14, prouvé par le
                    // rapport de plantage : getMediaProjection()
                    // exige qu'un service au premier plan de type
                    // mediaProjection tourne DÉJÀ (« Media projections
                    // require a foreground service of type
                    // MEDIA_PROJECTION »). Il faut donc appeler
                    // startForeground AVEC le type explicite en
                    // premier — la version à 2 arguments n'applique
                    // pas le type du manifeste sur Android 14, c'est
                    // ce qui faisait planter l'ancienne version — puis
                    // créer la projection.
                    val notif = Notifs.notification(this, "AI Gamer — Capture", "Capture d'écran en cours.")
                    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                        startForeground(
                            Notifs.CAPTURE_NOTIF_ID,
                            notif,
                            ServiceInfo.FOREGROUND_SERVICE_TYPE_MEDIA_PROJECTION
                        )
                    } else {
                        startForeground(Notifs.CAPTURE_NOTIF_ID, notif)
                    }
                    val manager = getSystemService(Context.MEDIA_PROJECTION_SERVICE) as MediaProjectionManager
                    val projection = manager.getMediaProjection(resultCode, data)
                    if (projection != null) {
                        mediaProjection = projection
                        startCapture(projection)
                    } else {
                        stopSelf()
                    }
                }
            }
        }
        return START_NOT_STICKY
    }

    private fun startCapture(projection: MediaProjection) {
        if (isCapturing) return
        val metrics = DisplayMetrics()
        val wm = getSystemService(Context.WINDOW_SERVICE) as WindowManager
        @Suppress("DEPRECATION")
        wm.defaultDisplay.getMetrics(metrics)
        val width = metrics.widthPixels
        val height = metrics.heightPixels
        val density = metrics.densityDpi

        val thread = HandlerThread("AIGamerCapture").apply { start() }
        captureThread = thread
        // Android 14 l'exige : le callback doit être enregistré
        // AVANT createVirtualDisplay, sinon IllegalStateException
        // (« Must register a callback before starting capture »)
        // et l'app plante dès que la capture démarre.
        projection.registerCallback(projectionCallback, Handler(thread.looper))
        val reader = ImageReader.newInstance(width, height, PixelFormat.RGBA_8888, 2)
        imageReader = reader
        reader.setOnImageAvailableListener({ r ->
            val image = r.acquireLatestImage() ?: return@setOnImageAvailableListener
            try {
                val bitmap = imageToBitmap(image)
                if (bitmap != null && LearningRecorder.isRecording) {
                    LearningRecorder.saveFrame(this, bitmap)
                    if (!bitmap.isRecycled) bitmap.recycle()
                } else {
                    bitmap?.recycle()
                }
            } catch (_: Exception) {
                // Une image illisible (tampon incomplet, format
                // inattendu) ne doit jamais faire planter l'app :
                // on jette simplement cette image.
            } finally {
                image.close()
            }
        }, Handler(thread.looper))

        virtualDisplay = projection.createVirtualDisplay(
            "AIGamerCapture",
            width,
            height,
            density,
            DisplayManager.VIRTUAL_DISPLAY_FLAG_AUTO_MIRROR,
            reader.surface,
            null,
            null
        )
        isCapturing = true
    }

    private fun imageToBitmap(image: android.media.Image): Bitmap? {
        val plane = image.planes[0]
        val buffer = plane.buffer
        val pixelStride = plane.pixelStride
        val rowStride = plane.rowStride
        val rowPadding = rowStride - pixelStride * image.width
        val bitmap = Bitmap.createBitmap(
            image.width + rowPadding / pixelStride,
            image.height,
            Bitmap.Config.ARGB_8888
        )
        bitmap.copyPixelsFromBuffer(buffer)
        return Bitmap.createBitmap(bitmap, 0, 0, image.width, image.height)
    }

    private fun stopCapture() {
        virtualDisplay?.release()
        virtualDisplay = null
        imageReader?.close()
        imageReader = null
        mediaProjection?.let {
            it.unregisterCallback(projectionCallback)
            it.stop()
        }
        mediaProjection = null
        captureThread?.quitSafely()
        captureThread = null
        isCapturing = false
    }

    override fun onDestroy() {
        stopCapture()
        Safety.removeListener(safetyListener)
        super.onDestroy()
    }

    override fun onBind(intent: Intent?): IBinder? = null
}
