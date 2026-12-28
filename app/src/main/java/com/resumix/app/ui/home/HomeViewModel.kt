package com.resumix.app.ui.home

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.resumix.app.ResumixApplication
import com.resumix.app.data.SummaryEntity
import com.resumix.app.summarizer.SummaryResult
import com.resumix.app.summarizer.TextSummarizer
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

data class HomeUiState(
    val texto: String = "",
    val proporcion: Float = 0.30f,
    val resultado: SummaryResult? = null,
    val verOriginal: Boolean = false,
    val guardado: Boolean = false,
    val cargando: Boolean = false
)

class HomeViewModel(application: Application) : AndroidViewModel(application) {

    private val dao = (application as ResumixApplication).database.summaryDao()

    private val _estado = MutableStateFlow(HomeUiState())
    val estado: StateFlow<HomeUiState> = _estado.asStateFlow()

    private var trabajo: Job? = null

    fun onTextoCambiado(nuevo: String) {
        trabajo?.cancel()
        _estado.update {
            it.copy(
                texto = nuevo,
                resultado = null,
                verOriginal = false,
                guardado = false,
                cargando = false
            )
        }
    }

    fun onProporcionCambiada(valor: Float) {
        _estado.update { it.copy(proporcion = valor) }
    }

    /** Resume con la longitud actual. Si ya había un cálculo en curso, lo reemplaza. */
    fun resumir() {
        val actual = _estado.value
        if (actual.texto.isBlank()) return
        trabajo?.cancel()
        _estado.update { it.copy(cargando = true) }
        trabajo = viewModelScope.launch {
            val resultado = withContext(Dispatchers.Default) {
                TextSummarizer.summarize(actual.texto, actual.proporcion)
            }
            _estado.update {
                it.copy(resultado = resultado, cargando = false, guardado = false)
            }
        }
    }

    fun mostrarOriginal(valor: Boolean) {
        _estado.update { it.copy(verOriginal = valor) }
    }

    /** Vuelve a la pantalla de entrada conservando el texto pegado. */
    fun editarTexto() {
        trabajo?.cancel()
        _estado.update { it.copy(resultado = null, verOriginal = false, cargando = false) }
    }

    /** Empieza de cero (conserva solo la longitud elegida). */
    fun nuevo() {
        trabajo?.cancel()
        _estado.update { HomeUiState(proporcion = it.proporcion) }
    }

    fun guardar() {
        val actual = _estado.value
        val resultado = actual.resultado ?: return
        if (actual.guardado) return
        viewModelScope.launch {
            dao.insert(
                SummaryEntity(
                    title = titulo(actual.texto),
                    originalText = actual.texto,
                    summaryText = resultado.summaryText,
                    originalWordCount = resultado.originalWordCount,
                    summaryWordCount = resultado.summaryWordCount,
                    reductionPercent = resultado.reductionPercent,
                    createdAt = System.currentTimeMillis()
                )
            )
            _estado.update { it.copy(guardado = true) }
        }
    }

    private fun titulo(texto: String): String =
        texto.trim().replace(Regex("\\s+"), " ").take(60).ifBlank { "Resumen sin título" }
}
