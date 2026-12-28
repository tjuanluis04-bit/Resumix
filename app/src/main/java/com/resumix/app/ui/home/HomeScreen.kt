package com.resumix.app.ui.home

import android.widget.Toast
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.selection.SelectionContainer
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.resumix.app.summarizer.SummaryResult
import com.resumix.app.ui.components.Encabezado
import com.resumix.app.ui.icons.ResumixIcons
import com.resumix.app.util.compartirTexto
import com.resumix.app.util.copiarAlPortapapeles
import com.resumix.app.util.leerPortapapeles
import java.text.NumberFormat
import kotlin.math.abs
import kotlin.math.roundToInt

private val PRESETS = listOf("Corto" to 0.15f, "Medio" to 0.30f, "Largo" to 0.50f)

@Composable
fun HomeScreen(viewModel: HomeViewModel) {
    val estado by viewModel.estado.collectAsStateWithLifecycle()
    val resultado = estado.resultado
    if (resultado == null) {
        PantallaEntrada(estado = estado, vm = viewModel)
    } else {
        PantallaResultado(estado = estado, resultado = resultado, vm = viewModel)
    }
}

// ───────────────────────── Entrada ─────────────────────────

@Composable
private fun PantallaEntrada(estado: HomeUiState, vm: HomeViewModel) {
    val contexto = LocalContext.current
    val palabras = remember(estado.texto) { contarPalabras(estado.texto) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .statusBarsPadding()
            .padding(horizontal = 20.dp)
    ) {
        Encabezado(
            titulo = "Resumix",
            subtitulo = "Pega un capítulo y quédate con lo esencial"
        )
        Spacer(Modifier.height(16.dp))

        OutlinedTextField(
            value = estado.texto,
            onValueChange = vm::onTextoCambiado,
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f),
            placeholder = { Text("Pega aquí el capítulo o fragmento que quieres resumir…") },
            shape = RoundedCornerShape(20.dp),
            textStyle = MaterialTheme.typography.bodyLarge
        )

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 4.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(
                text = "${formatoNumero(palabras)} palabras",
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Row {
                if (estado.texto.isNotEmpty()) {
                    TextButton(onClick = { vm.onTextoCambiado("") }) { Text("Borrar") }
                }
                TextButton(
                    onClick = {
                        val pegado = contexto.leerPortapapeles()
                        if (pegado.isNullOrBlank()) {
                            Toast.makeText(contexto, "El portapapeles está vacío", Toast.LENGTH_SHORT).show()
                        } else {
                            vm.onTextoCambiado(pegado)
                        }
                    }
                ) {
                    Icon(ResumixIcons.Paste, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(6.dp))
                    Text("Pegar")
                }
            }
        }

        Spacer(Modifier.height(8.dp))

        SelectorLongitud(
            proporcion = estado.proporcion,
            onCambio = vm::onProporcionCambiada,
            onTerminar = null
        )

        Spacer(Modifier.height(8.dp))

        Button(
            onClick = vm::resumir,
            enabled = estado.texto.isNotBlank() && !estado.cargando,
            modifier = Modifier
                .fillMaxWidth()
                .height(56.dp),
            shape = RoundedCornerShape(16.dp)
        ) {
            if (estado.cargando) {
                CircularProgressIndicator(
                    modifier = Modifier.size(22.dp),
                    strokeWidth = 2.5.dp,
                    color = MaterialTheme.colorScheme.onPrimary
                )
            } else {
                Icon(ResumixIcons.Summarize, contentDescription = null)
                Spacer(Modifier.width(10.dp))
                Text("Resumir", style = MaterialTheme.typography.titleMedium)
            }
        }

        Spacer(Modifier.height(16.dp))
    }
}

// ───────────────────────── Resultado ─────────────────────────

@Composable
private fun PantallaResultado(estado: HomeUiState, resultado: SummaryResult, vm: HomeViewModel) {
    val contexto = LocalContext.current
    val colorResaltado = MaterialTheme.colorScheme.secondaryContainer
    val textoResaltado = remember(resultado, colorResaltado) {
        construirResaltado(resultado, colorResaltado)
    }
    val scroll = rememberScrollState()
    LaunchedEffect(estado.verOriginal, resultado) { scroll.scrollTo(0) }

    val subtitulo = buildString {
        append("${resultado.selectedIndices.size} de ${resultado.originalSentences.size} frases")
        if (resultado.minutosAhorrados > 0) append(" · ahorras ≈ ${resultado.minutosAhorrados} min")
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .statusBarsPadding()
            .padding(horizontal = 20.dp)
    ) {
        Encabezado(titulo = "Tu resumen", subtitulo = subtitulo) {
            TextButton(onClick = vm::editarTexto) { Text("Editar") }
        }

        Spacer(Modifier.height(12.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Estadistica("Original", formatoNumero(resultado.originalWordCount), Modifier.weight(1f))
            Estadistica("Resumen", formatoNumero(resultado.summaryWordCount), Modifier.weight(1f))
            Estadistica("Reducción", "−${resultado.reductionPercent} %", Modifier.weight(1f))
        }

        Row(
            modifier = Modifier.padding(top = 10.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            FilterChip(
                selected = !estado.verOriginal,
                onClick = { vm.mostrarOriginal(false) },
                label = { Text("Resumen") }
            )
            FilterChip(
                selected = estado.verOriginal,
                onClick = { vm.mostrarOriginal(true) },
                label = { Text("Original resaltado") }
            )
        }

        Card(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f)
                .padding(top = 8.dp),
            shape = RoundedCornerShape(24.dp),
            colors = CardDefaults.cardColors(
                containerColor = MaterialTheme.colorScheme.surfaceContainerLow
            )
        ) {
            Column(
                modifier = Modifier
                    .verticalScroll(scroll)
                    .padding(20.dp)
            ) {
                SelectionContainer {
                    if (estado.verOriginal) {
                        Text(
                            text = textoResaltado,
                            style = MaterialTheme.typography.bodyMedium.copy(lineHeight = 22.sp),
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    } else {
                        Text(
                            text = resultado.summaryText.ifBlank { "No encontré texto para resumir." },
                            style = MaterialTheme.typography.bodyLarge.copy(
                                fontFamily = FontFamily.Serif,
                                lineHeight = 28.sp
                            ),
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    }
                }
            }
        }

        Spacer(Modifier.height(8.dp))

        SelectorLongitud(
            proporcion = estado.proporcion,
            onCambio = vm::onProporcionCambiada,
            onTerminar = vm::resumir
        )

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            AccionBoton(
                texto = "Copiar",
                icono = ResumixIcons.Copy,
                modifier = Modifier.weight(1f)
            ) {
                contexto.copiarAlPortapapeles("Resumen", resultado.summaryText)
                Toast.makeText(contexto, "Resumen copiado", Toast.LENGTH_SHORT).show()
            }
            AccionBoton(
                texto = "Compartir",
                icono = ResumixIcons.Share,
                modifier = Modifier.weight(1f)
            ) {
                contexto.compartirTexto("Compartir resumen", resultado.summaryText)
            }
            AccionBoton(
                texto = if (estado.guardado) "Guardado" else "Guardar",
                icono = if (estado.guardado) ResumixIcons.Check else ResumixIcons.History,
                modifier = Modifier.weight(1f),
                habilitado = !estado.guardado
            ) {
                vm.guardar()
            }
        }

        OutlinedButton(
            onClick = vm::nuevo,
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 8.dp, bottom = 16.dp)
                .height(48.dp),
            shape = RoundedCornerShape(14.dp)
        ) {
            Text("Nuevo resumen")
        }
    }
}

// ───────────────────────── Piezas ─────────────────────────

@Composable
private fun SelectorLongitud(
    proporcion: Float,
    onCambio: (Float) -> Unit,
    onTerminar: (() -> Unit)?
) {
    Column {
        Text(
            text = "Longitud del resumen · ${(proporcion * 100).roundToInt()} %",
            style = MaterialTheme.typography.labelLarge,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Row(
            modifier = Modifier.padding(top = 6.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            PRESETS.forEach { (nombre, valor) ->
                FilterChip(
                    selected = abs(proporcion - valor) < 0.005f,
                    onClick = {
                        onCambio(valor)
                        onTerminar?.invoke()
                    },
                    label = { Text(nombre) }
                )
            }
        }
        Slider(
            value = proporcion,
            onValueChange = onCambio,
            onValueChangeFinished = onTerminar,
            valueRange = 0.05f..0.6f
        )
    }
}

@Composable
private fun Estadistica(etiqueta: String, valor: String, modifier: Modifier = Modifier) {
    Card(
        modifier = modifier,
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceContainerHigh
        )
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 12.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = valor,
                style = MaterialTheme.typography.titleLarge,
                color = MaterialTheme.colorScheme.primary
            )
            Text(
                text = etiqueta,
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

@Composable
private fun AccionBoton(
    texto: String,
    icono: ImageVector,
    modifier: Modifier = Modifier,
    habilitado: Boolean = true,
    onClick: () -> Unit
) {
    FilledTonalButton(
        onClick = onClick,
        enabled = habilitado,
        modifier = modifier.height(48.dp),
        contentPadding = PaddingValues(horizontal = 8.dp),
        shape = RoundedCornerShape(14.dp)
    ) {
        Icon(icono, contentDescription = null, modifier = Modifier.size(18.dp))
        Spacer(Modifier.width(6.dp))
        Text(texto, style = MaterialTheme.typography.labelMedium, maxLines = 1)
    }
}

private fun construirResaltado(resultado: SummaryResult, fondo: Color): AnnotatedString =
    buildAnnotatedString {
        resultado.originalSentences.forEachIndexed { indice, frase ->
            if (indice in resultado.selectedIndices) {
                withStyle(SpanStyle(background = fondo, fontWeight = FontWeight.Medium)) {
                    append(frase)
                }
            } else {
                append(frase)
            }
            append(" ")
        }
    }

private fun contarPalabras(s: String): Int {
    var total = 0
    var dentro = false
    for (c in s) {
        if (c.isWhitespace()) {
            dentro = false
        } else if (!dentro) {
            dentro = true
            total++
        }
    }
    return total
}

private fun formatoNumero(n: Int): String = NumberFormat.getIntegerInstance().format(n)
