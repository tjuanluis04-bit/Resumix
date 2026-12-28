package com.resumix.app.ui.history

import android.widget.Toast
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.resumix.app.data.SummaryEntity
import com.resumix.app.ui.components.Encabezado
import com.resumix.app.ui.icons.ResumixIcons
import com.resumix.app.util.compartirTexto
import com.resumix.app.util.copiarAlPortapapeles
import java.text.DateFormat
import java.util.Date

@Composable
fun HistoryScreen(viewModel: HistoryViewModel) {
    val resumenes by viewModel.resumenes.collectAsStateWithLifecycle()
    val contexto = LocalContext.current
    var abierto by remember { mutableStateOf<SummaryEntity?>(null) }
    var confirmarBorrado by remember { mutableStateOf(false) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .statusBarsPadding()
            .padding(horizontal = 20.dp)
    ) {
        Encabezado(
            titulo = "Historial",
            subtitulo = when (resumenes.size) {
                0 -> "Aquí aparecerán tus resúmenes guardados"
                1 -> "1 resumen guardado"
                else -> "${resumenes.size} resúmenes guardados"
            }
        ) {
            if (resumenes.isNotEmpty()) {
                TextButton(onClick = { confirmarBorrado = true }) { Text("Borrar todo") }
            }
        }

        Spacer(Modifier.height(16.dp))

        if (resumenes.isEmpty()) {
            EstadoVacio()
        } else {
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                verticalArrangement = Arrangement.spacedBy(10.dp),
                contentPadding = PaddingValues(bottom = 16.dp)
            ) {
                items(resumenes, key = { it.id }) { resumen ->
                    TarjetaResumen(
                        resumen = resumen,
                        onAbrir = { abierto = resumen },
                        onEliminar = { viewModel.eliminar(resumen.id) }
                    )
                }
            }
        }
    }

    abierto?.let { resumen ->
        AlertDialog(
            onDismissRequest = { abierto = null },
            title = { Text(resumen.title, maxLines = 2, overflow = TextOverflow.Ellipsis) },
            text = {
                Column(
                    modifier = Modifier
                        .heightIn(max = 420.dp)
                        .verticalScroll(rememberScrollState())
                ) {
                    Text(
                        text = resumen.summaryText,
                        style = MaterialTheme.typography.bodyLarge.copy(fontFamily = FontFamily.Serif)
                    )
                }
            },
            confirmButton = {
                TextButton(onClick = { abierto = null }) { Text("Cerrar") }
            },
            dismissButton = {
                Row {
                    TextButton(
                        onClick = { contexto.compartirTexto("Compartir resumen", resumen.summaryText) }
                    ) { Text("Compartir") }
                    TextButton(
                        onClick = {
                            contexto.copiarAlPortapapeles("Resumen", resumen.summaryText)
                            Toast.makeText(contexto, "Resumen copiado", Toast.LENGTH_SHORT).show()
                        }
                    ) { Text("Copiar") }
                }
            }
        )
    }

    if (confirmarBorrado) {
        AlertDialog(
            onDismissRequest = { confirmarBorrado = false },
            title = { Text("¿Borrar todo el historial?") },
            text = { Text("Se eliminarán todos los resúmenes guardados. No se puede deshacer.") },
            confirmButton = {
                TextButton(
                    onClick = {
                        viewModel.eliminarTodo()
                        confirmarBorrado = false
                    }
                ) { Text("Borrar") }
            },
            dismissButton = {
                TextButton(onClick = { confirmarBorrado = false }) { Text("Cancelar") }
            }
        )
    }
}

@Composable
private fun EstadoVacio() {
    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
        Column(
            modifier = Modifier.padding(32.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Icon(
                imageVector = ResumixIcons.BookOpen,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.outline,
                modifier = Modifier.size(56.dp)
            )
            Spacer(Modifier.height(12.dp))
            Text(
                text = "Todavía no guardaste ningún resumen",
                style = MaterialTheme.typography.titleMedium,
                textAlign = TextAlign.Center
            )
            Spacer(Modifier.height(4.dp))
            Text(
                text = "Genera uno y toca «Guardar» para tenerlo aquí.",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center
            )
        }
    }
}

@Composable
private fun TarjetaResumen(
    resumen: SummaryEntity,
    onAbrir: () -> Unit,
    onEliminar: () -> Unit
) {
    val formato = remember { DateFormat.getDateTimeInstance(DateFormat.MEDIUM, DateFormat.SHORT) }

    Card(
        onClick = onAbrir,
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceContainerLow
        )
    ) {
        Row(
            modifier = Modifier.padding(start = 16.dp, top = 12.dp, bottom = 12.dp, end = 4.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = resumen.title,
                    style = MaterialTheme.typography.titleMedium,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = "${formato.format(Date(resumen.createdAt))} · −${resumen.reductionPercent} %",
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Spacer(Modifier.height(6.dp))
                Text(
                    text = resumen.summaryText,
                    style = MaterialTheme.typography.bodyMedium,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
            }
            IconButton(onClick = onEliminar) {
                Icon(ResumixIcons.Delete, contentDescription = "Eliminar resumen")
            }
        }
    }
}
