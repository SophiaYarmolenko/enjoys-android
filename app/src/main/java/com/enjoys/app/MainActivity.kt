package com.enjoys.app

import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import com.enjoys.app.data.auth.AuthManager
import com.enjoys.app.navigation.AppNavigation
import com.enjoys.app.ui.theme.EnjoysTheme
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        // Handle callback if app was launched via deep link
        handleAuthCallback(intent)

        setContent {
            EnjoysTheme {
                AppNavigation()
            }
        }
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        handleAuthCallback(intent)
    }

    private fun handleAuthCallback(intent: Intent?) {
        val code = AuthManager.extractCode(intent?.data) ?: return
        CoroutineScope(Dispatchers.Main).launch {
            AuthManager.exchangeCode(code)
        }
    }
}
