// Archivo de build de la raiz: declara los plugins (sin aplicarlos).
plugins {
    alias(libs.plugins.android.application) apply false
    alias(libs.plugins.kotlin.compose) apply false
}
