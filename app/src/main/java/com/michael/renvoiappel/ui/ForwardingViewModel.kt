package com.michael.renvoiappel.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.michael.renvoiappel.data.ForwardingState
import com.michael.renvoiappel.data.ForwardingStore
import com.michael.renvoiappel.data.ScheduleStore
import com.michael.renvoiappel.domain.Schedule
import com.michael.renvoiappel.schedule.ForwardingScheduler
import java.time.LocalDateTime
import com.michael.renvoiappel.data.TelephonyGateway
import com.michael.renvoiappel.domain.ForwardingType
import com.michael.renvoiappel.domain.MmiCodeBuilder
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class ForwardingViewModel(app: Application) : AndroidViewModel(app) {

    private val store = ForwardingStore(app)
    val gateway = TelephonyGateway(app)

    val state: StateFlow<ForwardingState> =
        store.state.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), ForwardingState())

    private val schedules = ScheduleStore(app)
    val scheduler = ForwardingScheduler(app)

    val scheduleList: StateFlow<List<Schedule>> =
        schedules.schedules.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    /** Enregistre une plage, programme ses alarmes, et l'applique tout de suite si on est dedans. */
    fun saveSchedule(schedule: Schedule) {
        viewModelScope.launch {
            val saved = schedules.save(schedule)
            scheduler.schedule(saved)
            if (saved.isActiveAt(LocalDateTime.now())) {
                activate(saved.type, saved.number, saved.delay)
            }
        }
    }

    fun setScheduleEnabled(schedule: Schedule, enabled: Boolean) {
        if (!enabled && schedule.isActiveAt(LocalDateTime.now())) deactivate(schedule.type)
        saveSchedule(schedule.copy(enabled = enabled))
    }

    fun deleteSchedule(schedule: Schedule) {
        viewModelScope.launch {
            scheduler.cancel(schedule.id)
            schedules.delete(schedule.id)
        }
    }

    fun activate(type: ForwardingType, number: String, delay: Int) {
        val normalized = MmiCodeBuilder.normalizeNumber(number) ?: return
        gateway.send(MmiCodeBuilder.activate(type, normalized, delay))
        viewModelScope.launch { store.markActive(type, normalized, delay) }
    }

    fun deactivate(type: ForwardingType) {
        gateway.send(MmiCodeBuilder.deactivate(type))
        viewModelScope.launch { store.markInactive(type) }
    }

    fun query(type: ForwardingType) {
        gateway.send(MmiCodeBuilder.query(type))
    }

    fun deactivateAll() {
        gateway.send(MmiCodeBuilder.deactivateAll())
        viewModelScope.launch { store.markAllInactive() }
    }
}
