package com.michael.renvoiappel

import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import com.michael.renvoiappel.data.TelephonyGateway
import com.michael.renvoiappel.schedule.Notifications
import com.michael.renvoiappel.ui.RenvoiApp
import com.michael.renvoiappel.ui.theme.RenvoiTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        if (savedInstanceState == null) handleScheduledCode(intent)
        setContent {
            RenvoiTheme {
                RenvoiApp()
            }
        }
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        handleScheduledCode(intent)
    }

    /** Appui sur une notification de renvoi programmé : on envoie le code au premier plan. */
    private fun handleScheduledCode(intent: Intent?) {
        val code = intent?.getStringExtra(Notifications.EXTRA_CODE) ?: return
        intent.removeExtra(Notifications.EXTRA_CODE)
        TelephonyGateway(this).send(code)
    }
}
