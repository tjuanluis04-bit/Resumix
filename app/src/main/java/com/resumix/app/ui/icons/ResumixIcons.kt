package com.resumix.app.ui.icons

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.graphics.vector.PathBuilder
import androidx.compose.ui.graphics.vector.path
import androidx.compose.ui.unit.dp

private fun icono(nombre: String, bloque: ImageVector.Builder.() -> Unit): ImageVector =
    ImageVector.Builder(
        name = nombre,
        defaultWidth = 24.dp,
        defaultHeight = 24.dp,
        viewportWidth = 24f,
        viewportHeight = 24f
    ).apply(bloque).build()

/** Trazo lineal con puntas y uniones redondeadas. El color real lo pone Icon(tint = ...). */
private fun ImageVector.Builder.trazo(ancho: Float = 2f, dibujo: PathBuilder.() -> Unit) {
    path(
        stroke = SolidColor(Color.Black),
        strokeLineWidth = ancho,
        strokeLineCap = StrokeCap.Round,
        strokeLineJoin = StrokeJoin.Round
    ) {
        dibujo()
    }
}

/**
 * Iconos propios de Resumix. Todos comparten el motivo de "líneas de texto"
 * para que la app se vea coherente con su icono de lanzador.
 */
object ResumixIcons {

    /** Varias líneas de texto que se condensan en una corta. */
    val Summarize: ImageVector = icono("Summarize") {
        trazo {
            moveTo(3f, 3f); lineTo(21f, 3f)
            moveTo(3f, 8f); lineTo(21f, 8f)
            moveTo(3f, 13f); lineTo(13f, 13f)
            moveTo(8f, 16f); lineTo(12f, 20f); lineTo(16f, 16f)
            moveTo(7f, 22f); lineTo(17f, 22f)
        }
    }

    /** Lista con viñetas: elementos guardados. */
    val History: ImageVector = icono("History") {
        trazo {
            moveTo(9f, 6f); lineTo(21f, 6f)
            moveTo(9f, 12f); lineTo(21f, 12f)
            moveTo(9f, 18f); lineTo(17f, 18f)
        }
        trazo(3.4f) {
            moveTo(4f, 6f); lineTo(4.1f, 6f)
            moveTo(4f, 12f); lineTo(4.1f, 12f)
            moveTo(4f, 18f); lineTo(4.1f, 18f)
        }
    }

    /** Flecha que sale de una bandeja. */
    val Share: ImageVector = icono("Share") {
        trazo {
            moveTo(12f, 3f); lineTo(12f, 14f)
            moveTo(8f, 7f); lineTo(12f, 3f); lineTo(16f, 7f)
            moveTo(5f, 13f); lineTo(5f, 19f); lineTo(19f, 19f); lineTo(19f, 13f)
        }
    }

    /** Portapapeles con flecha hacia abajo: pegar. */
    val Paste: ImageVector = icono("Paste") {
        trazo {
            moveTo(5f, 5f); lineTo(19f, 5f); lineTo(19f, 21f); lineTo(5f, 21f); close()
            moveTo(12f, 10f); lineTo(12f, 16f)
            moveTo(9f, 13f); lineTo(12f, 16f); lineTo(15f, 13f)
        }
        trazo(3f) { moveTo(9.5f, 3.5f); lineTo(14.5f, 3.5f) }
    }

    /** Portapapeles con check: copiar. */
    val Copy: ImageVector = icono("Copy") {
        trazo {
            moveTo(5f, 5f); lineTo(19f, 5f); lineTo(19f, 21f); lineTo(5f, 21f); close()
            moveTo(8.5f, 14f); lineTo(11f, 16.5f); lineTo(15.5f, 11f)
        }
        trazo(3f) { moveTo(9.5f, 3.5f); lineTo(14.5f, 3.5f) }
    }

    val Check: ImageVector = icono("Check") {
        trazo(2.4f) {
            moveTo(5f, 12.5f); lineTo(10f, 17.5f); lineTo(19f, 7f)
        }
    }

    /** Libro cerrado con lomo y líneas de texto (igual que el icono de lanzador). */
    val BookOpen: ImageVector = icono("BookOpen") {
        trazo {
            moveTo(5f, 3f); lineTo(19f, 3f); lineTo(19f, 21f); lineTo(5f, 21f); close()
            moveTo(8.5f, 3f); lineTo(8.5f, 21f)
            moveTo(11.5f, 8f); lineTo(16f, 8f)
            moveTo(11.5f, 12f); lineTo(16f, 12f)
            moveTo(11.5f, 16f); lineTo(14f, 16f)
        }
    }

    val Delete: ImageVector = icono("Delete") {
        trazo {
            moveTo(9f, 7f); lineTo(9f, 5f); lineTo(15f, 5f); lineTo(15f, 7f)
            moveTo(5f, 7f); lineTo(19f, 7f)
            moveTo(7f, 7f); lineTo(7f, 20f); lineTo(17f, 20f); lineTo(17f, 7f)
            moveTo(10f, 10f); lineTo(10f, 17f)
            moveTo(14f, 10f); lineTo(14f, 17f)
        }
    }
}
