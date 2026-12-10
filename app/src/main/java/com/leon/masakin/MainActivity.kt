package com.leon.masakin

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import com.leon.masakin.ui.navigation.MasakinRoot
import com.leon.masakin.ui.theme.MasakinTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            MasakinTheme {
                MasakinRoot()
            }
        }
    }
}
