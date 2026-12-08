package com.fana06.ternakku

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import com.fana06.ternakku.ui.navigation.TernakKUApp
import com.fana06.ternakku.ui.theme.TernakKUTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        val container = (application as TernakKUApplication).container
        setContent {
            TernakKUTheme {
                TernakKUApp(container = container)
            }
        }
    }
}
