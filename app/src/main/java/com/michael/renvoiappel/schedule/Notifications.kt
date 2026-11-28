package com.michael.renvoiappel.schedule

import android.Manifest
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.core.content.ContextCompat
import com.michael.renvoiappel.MainActivity
import com.michael.renvoiappel.R

object Notifications {
    private const val CHANNEL = "renvoi_programme"
    const val EXTRA_CODE = "code"

    private fun ensureChannel(context: Context) {
        val manager = context.getSystemService(NotificationManager::class.java)
        manager.createNotificationChannel(
            NotificationChannel(CHANNEL, "Renvoi programmé", NotificationManager.IMPORTANCE_HIGH),
        )
    }

    private fun canPost(context: Context): Boolean =
        android.os.Build.VERSION.SDK_INT < 33 ||
            ContextCompat.checkSelfPermission(context, Manifest.permission.POST_NOTIFICATIONS) ==
            PackageManager.PERMISSION_GRANTED

    /** Information simple : le renvoi a été appliqué automatiquement. */
    fun done(context: Context, id: Int, text: String) = post(context, id, text, null)

    /** Le téléphone a bloqué l'envoi automatique : un appui sur la notification l'envoie. */
    fun needsTap(context: Context, id: Int, text: String, code: String) {
        val intent = Intent(context, MainActivity::class.java)
            .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP)
            .putExtra(EXTRA_CODE, code)
        val pi = PendingIntent.getActivity(
            context, id, intent, PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
        )
        post(context, id, "$text Touchez pour confirmer.", pi)
    }

    private fun post(context: Context, id: Int, text: String, tap: PendingIntent?) {
        if (!canPost(context)) return
        ensureChannel(context)
        val builder = NotificationCompat.Builder(context, CHANNEL)
            .setSmallIcon(R.drawable.ic_notification)
            .setContentTitle("Renvoi d'appel")
            .setContentText(text)
            .setStyle(NotificationCompat.BigTextStyle().bigText(text))
            .setAutoCancel(true)
            .setPriority(NotificationCompat.PRIORITY_HIGH)
        if (tap != null) builder.setContentIntent(tap)
        @Suppress("MissingPermission")
        NotificationManagerCompat.from(context).notify(id, builder.build())
    }
}
