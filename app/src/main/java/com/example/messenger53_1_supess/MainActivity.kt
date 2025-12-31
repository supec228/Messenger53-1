package com.example.messenger53_1_supess

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import com.example.messenger53_1_supess.screen.MainScreen
import com.example.messenger53_1_supess.ui.theme.Messenger531Theme
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            Messenger531Theme{
                MainScreen()
            }
        }
    }
}