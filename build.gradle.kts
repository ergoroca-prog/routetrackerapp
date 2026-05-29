// Top-level build file where you can add configuration options common to all sub-projects/modules.
plugins {
    id("com.android.application") version "8.4.0" apply false
    id("com.android.library") version "8.4.0" apply false
    id("org.jetbrains.kotlin.android") version "2.0.0" apply false
    id("com.google.devtools.ksp") version "2.0.0-1.0.24" apply false
    id("com.google.dagger.hilt.android") version "2.48" apply false
    id("org.jetbrains.kotlin.plugin.compose") version "2.0.0" apply false
}
tasks.register<Copy>("copyApkToRoot") {
    group = "build"
    description = "Copia el APK de depuración a la carpeta raíz del proyecto"
    
    // Dependemos de que se haya creado el APK primero
    dependsOn("assembleDebug")
    
    // De dónde viene
    from("build/outputs/apk/debug/app-debug.apk")
    
    // A dónde va (carpeta raíz del proyecto)
    into("$rootDir")
    
    // Nombre final del archivo
    rename { "RouteTracker-Debug.apk" }
}