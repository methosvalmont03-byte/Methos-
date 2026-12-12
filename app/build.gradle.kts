plugins {
    id("com.android.application")
    id("org.jetbrains.kotlin.android")
}

android {
    namespace = "com.aigamer.app"
    compileSdk = 34

    defaultConfig {
        applicationId = "com.aigamer.app"
        minSdk = 26
        targetSdk = 34
        versionCode = 16
        versionName = "1.5.0"

        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
    }

    buildTypes {
        release {
            isMinifyEnabled = false
            proguardFiles(
                getDefaultProguardFile("proguard-android-optimize.txt"),
                "proguard-rules.pro"
            )
        }
    }
    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }
    kotlinOptions {
        jvmTarget = "17"
    }
    buildFeatures {
        compose = true
    }
    composeOptions {
        kotlinCompilerExtensionVersion = "1.5.14"
    }
    packaging {
        resources {
            excludes += "/META-INF/{AL2.0,LGPL2.1}"
        }
    }
}

dependencies {
    val composeBom = platform("androidx.compose:compose-bom:2024.06.00")
    implementation(composeBom)
    androidTestImplementation(composeBom)

    implementation("androidx.core:core-ktx:1.13.1")
    implementation("androidx.lifecycle:lifecycle-runtime-ktx:2.8.1")
    implementation("androidx.lifecycle:lifecycle-runtime-compose:2.8.1")
    implementation("androidx.activity:activity-compose:1.9.0")
    implementation("androidx.compose.ui:ui")
    implementation("androidx.compose.ui:ui-graphics")
    implementation("androidx.compose.ui:ui-tooling-preview")
    implementation("androidx.compose.material3:material3")
    implementation("androidx.compose.material:material-icons-core")
    // Icônes étendues : ExpandLess, ExpandMore et Stop ne sont pas
    // dans material-icons-core, d'où les erreurs « Unresolved
    // reference » du build #3. Sans cette ligne, MainActivity.kt
    // ne compile pas.
    implementation("androidx.compose.material:material-icons-extended")
    // Nécessaire pour le thème XML : le parent
    // Theme.Material3.Dark.NoActionBar et les attributs colorPrimary,
    // colorPrimaryContainer, colorSecondary, colorError utilisés dans
    // res/values/themes.xml viennent de cette bibliothèque
    // (Material Components), pas de Compose material3. Sans elle,
    // le build échoue sur ':app:processDebugResources' avec
    // "Android resource linking failed".
    implementation("com.google.android.material:material:1.12.0")
    debugImplementation("androidx.compose.ui:ui-tooling")
    debugImplementation("androidx.compose.ui:ui-test-manifest")
}
