package com.michael.renvoiappel.data

import android.content.Context
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.michael.renvoiappel.domain.ForwardingType
import com.michael.renvoiappel.domain.MmiCodeBuilder
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

internal val Context.dataStore by preferencesDataStore(name = "renvoi")

/** Dernier état connu d'un renvoi : le numéro s'il a été activé depuis l'app, sinon null. */
data class ForwardingState(
    val activeNumbers: Map<ForwardingType, String> = emptyMap(),
    val noReplyDelay: Int = MmiCodeBuilder.DEFAULT_DELAY,
    val recentNumbers: List<String> = emptyList(),
)

class ForwardingStore(private val context: Context) {

    private fun activeKey(type: ForwardingType) = stringPreferencesKey("active_${type.name}")
    private val delayKey = intPreferencesKey("no_reply_delay")
    private val recentKey = stringPreferencesKey("recent_numbers")

    val state: Flow<ForwardingState> = context.dataStore.data.map { prefs ->
        ForwardingState(
            activeNumbers = ForwardingType.entries
                .mapNotNull { t -> prefs[activeKey(t)]?.let { t to it } }
                .toMap(),
            noReplyDelay = prefs[delayKey] ?: MmiCodeBuilder.DEFAULT_DELAY,
            recentNumbers = prefs[recentKey]?.split(SEPARATOR)?.filter { it.isNotEmpty() } ?: emptyList(),
        )
    }

    suspend fun markActive(type: ForwardingType, number: String, delay: Int) {
        context.dataStore.edit { prefs ->
            prefs[activeKey(type)] = number
            if (type == ForwardingType.NO_REPLY) prefs[delayKey] = delay
            val previous = prefs[recentKey]?.split(SEPARATOR)?.filter { it.isNotEmpty() } ?: emptyList()
            val recent = (previous - number + number).takeLast(MAX_RECENT)
            prefs[recentKey] = recent.joinToString(SEPARATOR)
        }
    }

    suspend fun markInactive(type: ForwardingType) {
        context.dataStore.edit { it.remove(activeKey(type)) }
    }

    suspend fun markAllInactive() {
        context.dataStore.edit { prefs -> ForwardingType.entries.forEach { prefs.remove(activeKey(it)) } }
    }

    private companion object {
        const val MAX_RECENT = 5
        const val SEPARATOR = "|"
    }
}
