// Archivo de build de la raiz: declara los plugins (sin aplicarlos).
plugins {
    alias(libs.plugins.android.application) apply false
    alias(libs.plugins.kotlin.compose) apply false
    alias(libs.plugins.ksp) apply false          // genera el codigo de Room (reemplaza a kapt)
    alias(libs.plugins.androidx.room) apply false // exporta el esquema de la base de datos
}
