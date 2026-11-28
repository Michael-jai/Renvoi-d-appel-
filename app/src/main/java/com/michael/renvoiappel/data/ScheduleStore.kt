package com.michael.renvoiappel.data

import android.content.Context
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import com.michael.renvoiappel.domain.Schedule
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map

class ScheduleStore(private val context: Context) {

    private val key = stringPreferencesKey("schedules")

    val schedules: Flow<List<Schedule>> = context.dataStore.data.map { prefs ->
        prefs[key].orEmpty().lines().mapNotNull { Schedule.decode(it) }
    }

    suspend fun all(): List<Schedule> = schedules.first()

    suspend fun get(id: Int): Schedule? = all().firstOrNull { it.id == id }

    /** Ajoute ou remplace une plage. Un id à 0 crée une nouvelle plage. Retourne la plage enregistrée. */
    suspend fun save(schedule: Schedule): Schedule {
        var saved = schedule
        context.dataStore.edit { prefs ->
            val list = prefs[key].orEmpty().lines().mapNotNull { Schedule.decode(it) }
            if (saved.id == 0) saved = saved.copy(id = (list.maxOfOrNull { it.id } ?: 0) + 1)
            val updated = list.filter { it.id != saved.id } + saved
            prefs[key] = updated.joinToString("\n") { it.encode() }
        }
        return saved
    }

    suspend fun delete(id: Int) {
        context.dataStore.edit { prefs ->
            val list = prefs[key].orEmpty().lines().mapNotNull { Schedule.decode(it) }
            prefs[key] = list.filter { it.id != id }.joinToString("\n") { it.encode() }
        }
    }
}
