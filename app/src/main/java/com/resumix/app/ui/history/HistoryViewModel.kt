package com.resumix.app.ui.history

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.resumix.app.ResumixApplication
import com.resumix.app.data.SummaryEntity
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class HistoryViewModel(application: Application) : AndroidViewModel(application) {

    private val dao = (application as ResumixApplication).database.summaryDao()

    val resumenes: StateFlow<List<SummaryEntity>> = dao.getAll()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    fun eliminar(id: Long) {
        viewModelScope.launch { dao.deleteById(id) }
    }

    fun eliminarTodo() {
        viewModelScope.launch { dao.deleteAll() }
    }
}
