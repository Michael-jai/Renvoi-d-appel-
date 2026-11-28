package com.michael.renvoiappel.data

import android.Manifest
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import androidx.core.content.ContextCompat

/**
 * Envoie un code MMI à l'opérateur.
 *
 * Avec la permission CALL_PHONE, le code est composé directement et l'opérateur
 * répond dans une fenêtre système. Sans elle, le clavier s'ouvre pré-rempli.
 */
class TelephonyGateway(private val context: Context) {

    fun hasCallPermission(): Boolean =
        ContextCompat.checkSelfPermission(context, Manifest.permission.CALL_PHONE) ==
            PackageManager.PERMISSION_GRANTED

    /** Construit l'URI tel: en encodant correctement * et #. */
    fun buildUri(code: String): Uri = Uri.fromParts("tel", code, null)

    fun send(code: String) {
        val action = if (hasCallPermission()) Intent.ACTION_CALL else Intent.ACTION_DIAL
        val intent = Intent(action, buildUri(code)).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        context.startActivity(intent)
    }
}
