package com.michael.renvoiappel

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import com.michael.renvoiappel.ui.RenvoiApp
import com.michael.renvoiappel.ui.theme.RenvoiTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            RenvoiTheme {
                RenvoiApp()
            }
        }
    }
}
