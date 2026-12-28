package com.resumix.app.ui

import androidx.compose.animation.Crossfade
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.consumeWindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.resumix.app.ui.history.HistoryScreen
import com.resumix.app.ui.history.HistoryViewModel
import com.resumix.app.ui.home.HomeScreen
import com.resumix.app.ui.home.HomeViewModel
import com.resumix.app.ui.icons.ResumixIcons

@Composable
fun ResumixApp(
    incomingSharedText: String?,
    onSharedTextConsumed: () -> Unit
) {
    var pestana by rememberSaveable { mutableStateOf(0) }

    // ViewModels a nivel de Activity: el estado sobrevive al cambiar de pestaña.
    val homeViewModel: HomeViewModel = viewModel()
    val historyViewModel: HistoryViewModel = viewModel()

    LaunchedEffect(incomingSharedText) {
        if (incomingSharedText != null) {
            homeViewModel.onTextoCambiado(incomingSharedText)
            pestana = 0
            onSharedTextConsumed()
        }
    }

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        contentWindowInsets = WindowInsets(0.dp, 0.dp, 0.dp, 0.dp),
        bottomBar = {
            NavigationBar {
                NavigationBarItem(
                    selected = pestana == 0,
                    onClick = { pestana = 0 },
                    icon = { Icon(ResumixIcons.Summarize, contentDescription = null) },
                    label = { Text("Resumir") }
                )
                NavigationBarItem(
                    selected = pestana == 1,
                    onClick = { pestana = 1 },
                    icon = { Icon(ResumixIcons.History, contentDescription = null) },
                    label = { Text("Historial") }
                )
            }
        }
    ) { padding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .consumeWindowInsets(padding)
                .imePadding()
        ) {
            Crossfade(targetState = pestana, label = "pestanas") { destino ->
                if (destino == 0) {
                    HomeScreen(viewModel = homeViewModel)
                } else {
                    HistoryScreen(viewModel = historyViewModel)
                }
            }
        }
    }
}
