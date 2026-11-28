package com.michael.renvoiappel.schedule

import android.app.AlarmManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.os.Build
import com.michael.renvoiappel.domain.Schedule
import java.time.LocalDateTime
import java.time.ZoneId

/** Programme, pour chaque plage, une alarme au prochain début ou à la prochaine fin. */
class ForwardingScheduler(private val context: Context) {

    private val alarms = context.getSystemService(AlarmManager::class.java)

    fun canUseExactAlarms(): Boolean =
        Build.VERSION.SDK_INT < Build.VERSION_CODES.S || alarms.canScheduleExactAlarms()

    fun schedule(schedule: Schedule, now: LocalDateTime = LocalDateTime.now()) {
        cancel(schedule.id)
        val (time, activate) = schedule.nextTransition(now) ?: return
        val millis = time.atZone(ZoneId.systemDefault()).toInstant().toEpochMilli()
        val pi = pendingIntent(schedule.id, activate)
        if (canUseExactAlarms()) {
            alarms.setExactAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, millis, pi)
        } else {
            alarms.setWindow(AlarmManager.RTC_WAKEUP, millis, WINDOW_MS, pi)
        }
    }

    fun cancel(id: Int) {
        alarms.cancel(pendingIntent(id, true))
        alarms.cancel(pendingIntent(id, false))
    }

    private fun pendingIntent(id: Int, activate: Boolean): PendingIntent {
        val intent = Intent(context, ScheduleReceiver::class.java)
            .setAction(if (activate) ScheduleReceiver.ACTION_START else ScheduleReceiver.ACTION_END)
            .putExtra(ScheduleReceiver.EXTRA_ID, id)
        return PendingIntent.getBroadcast(
            context, id * 2 + if (activate) 0 else 1, intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
        )
    }

    private companion object {
        const val WINDOW_MS = 5 * 60 * 1000L
    }
}
