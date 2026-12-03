package com.ysandro.ootaitoolkit

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import com.ysandro.ootaitoolkit.ui.OotAiToolkitApp
import com.ysandro.ootaitoolkit.ui.theme.OotAiToolkitTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            OotAiToolkitTheme {
                OotAiToolkitApp()
            }
        }
    }
}
