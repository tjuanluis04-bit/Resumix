// AGP 9 trae Kotlin integrado: NO se aplica org.jetbrains.kotlin.android.
// Por defecto, AGP 9.0-9.5 fija el Kotlin integrado en 2.2.10 aunque el
// plugin de Compose pida 2.3.21; este bloque fuerza el compilador real
// a 2.3.21 para que coincida con el Compose Compiler (si no, Compose
// tira "this version of the Compose Compiler requires Kotlin version X").
buildscript {
    dependencies {
        classpath("org.jetbrains.kotlin:kotlin-gradle-plugin:2.3.21")
    }
}

plugins {
    id("com.android.application") version "9.3.0" apply false
    id("org.jetbrains.kotlin.plugin.compose") version "2.3.21" apply false
    id("com.google.devtools.ksp") version "2.3.8" apply false
}
