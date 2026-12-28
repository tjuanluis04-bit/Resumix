# Resumix

Resumidor de capítulos para Android, **100 % local**: pegas el texto, eliges la longitud y obtienes un resumen. Sin internet, sin API keys, sin cuentas; la app ni siquiera declara el permiso `INTERNET`.

## Qué hace

- Pegas un capítulo (o lo compartes desde otra app con **Compartir → Resumix**).
- Eliges la longitud con presets (Corto / Medio / Largo) o con el slider; al soltar el slider el resumen se recalcula solo.
- Ves palabras originales vs. resumen, % de reducción y minutos de lectura ahorrados.
- Alternas entre el **resumen** y el **texto original con las frases elegidas resaltadas**.
- Copias, compartes o guardas en el **historial** (Room, solo en tu teléfono).
- Tema claro/oscuro "papel y tinta", iconos vectoriales propios e icono adaptativo (con capa monocromática para iconos temáticos de Android 13+).

## Cómo funciona el resumen

Resumen **extractivo**: parte el texto en oraciones (respeta abreviaturas como "Sr.", iniciales, diálogos con raya "—" y saltos de línea de PDFs), puntúa cada oración por la frecuencia de sus palabras relevantes (sin stopwords en español/inglés), normaliza por longitud y se queda con las mejores **en su orden original**. No reescribe: elige las frases más representativas del propio texto.

## Compilar el APK con GitHub Actions

1. Sube el proyecto a un repositorio de GitHub (cualquier rama).
2. Pestaña **Actions → Build APK** (corre sola en cada push; también con *Run workflow*).
3. Al terminar, entra a la ejecución y descarga el artifact **resumix-debug-apk** (un zip que trae `app-debug.apk`).
4. Instala el APK en el teléfono (hay que permitir "instalar apps de orígenes desconocidos").

El workflow no necesita `gradlew`: la acción `gradle/actions/setup-gradle` instala Gradle 9.5.0 directamente.

## Versiones fijadas

| Pieza | Versión |
|---|---|
| Android Gradle Plugin | 9.3.0 (trae Kotlin integrado; por eso no se aplica `org.jetbrains.kotlin.android`) |
| Kotlin | 2.3.21 (la fija el plugin de Compose en `build.gradle.kts`) |
| Gradle | 9.5.0 (lo instala la acción de GitHub) |
| JDK | 17 (Temurin) |
| compileSdk / targetSdk / minSdk | 37 / 36 / 26 |
| Compose BOM | 2026.08.00 (Compose 1.12 exige compileSdk 37 y AGP 9.1.1+) |
| Room + KSP | 2.8.5 + 2.3.8 |

## Abrir en Android Studio

*File → Open* sobre esta carpeta. Como el repo no trae el Gradle Wrapper, Android Studio ofrecerá crearlo; usa Gradle 9.5.0 y JDK 17 o superior. Si tienes Gradle instalado, también sirve `gradle wrapper --gradle-version 9.5.0` una vez.

## Estructura

```
app/src/main/java/com/resumix/app/
├── MainActivity.kt, ResumixApplication.kt
├── summarizer/   TextSummarizer.kt, StopWords.kt
├── data/         SummaryEntity.kt, SummaryDao.kt, AppDatabase.kt
├── util/         ContextExt.kt
└── ui/
    ├── ResumixApp.kt            (pestañas Resumir / Historial)
    ├── theme/                   Color.kt, Type.kt, Theme.kt
    ├── icons/ResumixIcons.kt    (iconos vectoriales propios)
    ├── components/Encabezado.kt
    ├── home/                    HomeScreen.kt, HomeViewModel.kt
    └── history/                 HistoryScreen.kt, HistoryViewModel.kt
```
