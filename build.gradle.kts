// Top-level build file — AI Gamer v2 (refonte UI uniquement)
//
// Attention : le plugin 'org.jetbrains.kotlin.plugin.compose'
// n'existe qu'à partir de Kotlin 2.0. En Kotlin 1.9.24, Compose
// se configure avec composeOptions.kotlinCompilerExtensionVersion
// dans app/build.gradle.kts (voir ce fichier). L'ajouter ici
// faisait échouer le build GitHub Actions :
// "Plugin [id: 'org.jetbrains.kotlin.plugin.compose',
// version: '1.9.24'] was not found".
plugins {
    id("com.android.application") version "8.5.2" apply false
    id("org.jetbrains.kotlin.android") version "1.9.24" apply false
}
