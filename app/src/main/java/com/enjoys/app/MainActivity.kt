package com.enjoys.app

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import com.enjoys.app.navigation.AppNavigation
import com.enjoys.app.ui.theme.EnjoysTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            EnjoysTheme {
                AppNavigation()
            }
        }
    }
}
