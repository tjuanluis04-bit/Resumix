package com.resumix.app

import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.mutableStateOf
import com.resumix.app.ui.ResumixApp
import com.resumix.app.ui.theme.ResumixTheme

class MainActivity : ComponentActivity() {

    private val textoCompartido = mutableStateOf<String?>(null)

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        if (savedInstanceState == null) leerIntent(intent)
        setContent {
            ResumixTheme {
                ResumixApp(
                    incomingSharedText = textoCompartido.value,
                    onSharedTextConsumed = { textoCompartido.value = null }
                )
            }
        }
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        setIntent(intent)
        leerIntent(intent)
    }

    private fun leerIntent(intent: Intent?) {
        if (intent?.action == Intent.ACTION_SEND && intent.type == "text/plain") {
            intent.getStringExtra(Intent.EXTRA_TEXT)?.let { textoCompartido.value = it }
        }
    }
}
