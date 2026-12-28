package com.resumix.app.summarizer

import kotlin.math.ln
import kotlin.math.roundToInt

/**
 * Resultado de resumir un texto.
 *
 * @property summarySentences oraciones elegidas, en su orden original
 * @property originalSentences todo el texto dividido en oraciones
 * @property selectedIndices posiciones (en originalSentences) que quedaron en el resumen
 */
data class SummaryResult(
    val summarySentences: List<String>,
    val originalSentences: List<String>,
    val selectedIndices: Set<Int>,
    val originalWordCount: Int,
    val summaryWordCount: Int
) {
    val summaryText: String
        get() = summarySentences.joinToString(" ")

    val reductionPercent: Int
        get() = if (originalWordCount == 0) 0
        else (100 - summaryWordCount * 100 / originalWordCount).coerceIn(0, 100)

    /** Minutos de lectura que te ahorras, a ~200 palabras por minuto. */
    val minutosAhorrados: Int
        get() = ((originalWordCount - summaryWordCount).coerceAtLeast(0) / 200f).roundToInt()
}

/**
 * Resumidor extractivo, 100% local: no usa red ni API. Puntúa cada oración
 * por la frecuencia de sus palabras relevantes (sin stopwords), normaliza por
 * longitud para no favorecer siempre a las más largas y conserva las mejores
 * en su orden original.
 */
object TextSummarizer {

    private const val PUNTO_PROTEGIDO = "∯"

    // Fin de oración: signo final + espacio + inicio típico de otra oración
    // (mayúscula, número, comillas, raya de diálogo, ¿ ¡). También corta en líneas en blanco.
    private val limiteOracion = Regex(
        "(?<=[.!?…])\\s+(?=[\"'“‘«—¿¡A-ZÁÉÍÓÚÑ0-9])|\\n{2,}"
    )

    // Iniciales sueltas: "J. R. R. Tolkien"
    private val inicial = Regex("\\b(\\p{Lu})\\.(?=\\s+\\p{Lu})")

    // "etc." NO va aquí: casi siempre cierra la oración y debe cortar.
    private val abreviaturas: List<Regex> = listOf(
        "sr.", "sra.", "srta.", "dr.", "dra.", "ud.", "uds.", "p.ej.",
        "mr.", "mrs.", "ms.", "vs.", "ej.", "aprox.", "núm.", "pág.", "cap.", "av."
    ).map { Regex("(?i)\\b" + Regex.escape(it)) }

    private val palabra = Regex("[\\p{L}\\p{N}]+")

    fun summarize(texto: String, proporcion: Float): SummaryResult {
        val limpio = normalizar(texto)
        if (limpio.isEmpty()) {
            return SummaryResult(emptyList(), emptyList(), emptySet(), 0, 0)
        }

        val oraciones = dividirOraciones(limpio)
        val palabrasOriginal = contarPalabras(limpio)
        if (oraciones.isEmpty()) {
            return SummaryResult(emptyList(), emptyList(), emptySet(), palabrasOriginal, 0)
        }

        val objetivo = (oraciones.size * proporcion).roundToInt().coerceIn(1, oraciones.size)
        if (objetivo >= oraciones.size) {
            return SummaryResult(
                summarySentences = oraciones,
                originalSentences = oraciones,
                selectedIndices = oraciones.indices.toSet(),
                originalWordCount = palabrasOriginal,
                summaryWordCount = palabrasOriginal
            )
        }

        val tokens: List<List<String>> = oraciones.map { tokenizar(it) }
        val relevantes: List<List<String>> = tokens.map { lista ->
            lista.filter { it.length > 2 && it !in StopWords.set }
        }

        val frecuencia = HashMap<String, Int>()
        relevantes.forEach { lista ->
            lista.forEach { frecuencia[it] = (frecuencia[it] ?: 0) + 1 }
        }

        val puntajes: List<Pair<Int, Double>> = tokens.indices.map { i ->
            val rel = relevantes[i]
            val puntaje = if (tokens[i].size < 4 || rel.isEmpty()) {
                0.0
            } else {
                rel.sumOf { frecuencia.getValue(it) }.toDouble() / ln(rel.size + 2.0)
            }
            i to puntaje
        }

        val seleccion: Set<Int> = puntajes
            .sortedByDescending { it.second }
            .take(objetivo)
            .map { it.first }
            .toSortedSet()

        val elegidas = seleccion.map { oraciones[it] }

        return SummaryResult(
            summarySentences = elegidas,
            originalSentences = oraciones,
            selectedIndices = seleccion,
            originalWordCount = palabrasOriginal,
            summaryWordCount = elegidas.sumOf { contarPalabras(it) }
        )
    }

    /** Une saltos de línea de "ajuste de renglón" y conserva los párrafos (línea en blanco). */
    private fun normalizar(texto: String): String =
        texto
            .replace("\r\n", "\n")
            .replace('\u00A0', ' ')
            .replace(Regex("[ \\t]+"), " ")
            .replace(Regex(" ?\\n ?"), "\n")
            .replace(Regex("-\\n(?=\\p{Ll})"), "")
            .replace(Regex("(?<!\\n)\\n(?!\\n)"), " ")
            .replace(Regex("\\n{3,}"), "\n\n")
            .replace(Regex(" {2,}"), " ")
            .trim()

    private fun dividirOraciones(texto: String): List<String> {
        var protegido = texto
        abreviaturas.forEach { patron ->
            protegido = patron.replace(protegido) { m -> m.value.dropLast(1) + PUNTO_PROTEGIDO }
        }
        protegido = inicial.replace(protegido, "\$1" + PUNTO_PROTEGIDO)

        return protegido
            .split(limiteOracion)
            .map { it.replace(PUNTO_PROTEGIDO, ".").trim() }
            .filter { palabra.containsMatchIn(it) }
    }

    private fun tokenizar(s: String): List<String> =
        palabra.findAll(s.lowercase()).map { it.value }.toList()

    private fun contarPalabras(s: String): Int =
        palabra.findAll(s).count()
}
