package com.michael.renvoiappel.schedule

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import com.michael.renvoiappel.data.ForwardingStore
import com.michael.renvoiappel.data.ScheduleStore
import com.michael.renvoiappel.domain.MmiCodeBuilder
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch
import kotlinx.coroutines.suspendCancellableCoroutine
import java.time.format.DateTimeFormatter
import kotlin.coroutines.resume

/**
 * Reçoit les alarmes de début et de fin de plage, ainsi que le redémarrage du téléphone
 * et les changements d'heure, pour reprogrammer les alarmes.
 */
class ScheduleReceiver : BroadcastReceiver() {

    override fun onReceive(context: Context, intent: Intent) {
        val app = context.applicationContext
        val pending = goAsync()
        scope.launch {
            try {
                when (intent.action) {
                    ACTION_START, ACTION_END -> handleTransition(app, intent)
                    else -> rescheduleAll(app)
                }
            } finally {
                pending.finish()
            }
        }
    }

    private suspend fun handleTransition(context: Context, intent: Intent) {
        val id = intent.getIntExtra(EXTRA_ID, -1)
        val schedule = ScheduleStore(context).get(id) ?: return
        val activate = intent.action == ACTION_START
        val code = if (activate) {
            MmiCodeBuilder.activate(schedule.type, schedule.number, schedule.delay)
        } else {
            MmiCodeBuilder.deactivate(schedule.type)
        }

        val ok = suspendCancellableCoroutine { cont -> UssdSender(context).send(code) { cont.resume(it) } }

        val store = ForwardingStore(context)
        if (activate) store.markActive(schedule.type, schedule.number, schedule.delay)
        else store.markInactive(schedule.type)

        val hhmm = DateTimeFormatter.ofPattern("HH:mm")
        val label = schedule.type.label.lowercase()
        val text = if (activate) {
            "Renvoi $label vers ${schedule.number} jusqu'à ${schedule.end.format(hhmm)}."
        } else {
            "Fin du renvoi $label."
        }
        if (ok) Notifications.done(context, id, text) else Notifications.needsTap(context, id, text, code)

        ForwardingScheduler(context).schedule(schedule)
    }

    companion object {
        const val ACTION_START = "com.michael.renvoiappel.SCHEDULE_START"
        const val ACTION_END = "com.michael.renvoiappel.SCHEDULE_END"
        const val EXTRA_ID = "id"

        private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Main)

        suspend fun rescheduleAll(context: Context) {
            val scheduler = ForwardingScheduler(context)
            ScheduleStore(context).all().forEach { scheduler.schedule(it) }
        }
    }
}
