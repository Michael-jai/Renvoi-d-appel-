package com.michael.renvoiappel.schedule

import android.Manifest
import android.annotation.SuppressLint
import android.content.Context
import android.content.pm.PackageManager
import android.os.Handler
import android.os.Looper
import android.telephony.TelephonyManager
import androidx.core.content.ContextCompat

/**
 * Envoie un code au réseau sans ouvrir d'écran, quand le téléphone l'accepte.
 * [onResult] reçoit true si l'opérateur a répondu, false sinon (ou après 20 s sans réponse).
 */
class UssdSender(private val context: Context) {

    @SuppressLint("MissingPermission")
    fun send(code: String, onResult: (Boolean) -> Unit) {
        val granted = ContextCompat.checkSelfPermission(context, Manifest.permission.CALL_PHONE) ==
            PackageManager.PERMISSION_GRANTED
        val telephony = context.getSystemService(TelephonyManager::class.java)
        if (!granted || telephony == null) {
            onResult(false)
            return
        }
        val handler = Handler(Looper.getMainLooper())
        var done = false
        fun finish(ok: Boolean) {
            if (done) return
            done = true
            onResult(ok)
        }
        handler.postDelayed({ finish(false) }, TIMEOUT_MS)
        try {
            telephony.sendUssdRequest(code, object : TelephonyManager.UssdResponseCallback() {
                override fun onReceiveUssdResponse(tm: TelephonyManager, request: String, response: CharSequence) {
                    finish(true)
                }

                override fun onReceiveUssdResponseFailed(tm: TelephonyManager, request: String, failureCode: Int) {
                    finish(false)
                }
            }, handler)
        } catch (e: RuntimeException) {
            finish(false)
        }
    }

    private companion object {
        const val TIMEOUT_MS = 20_000L
    }
}
