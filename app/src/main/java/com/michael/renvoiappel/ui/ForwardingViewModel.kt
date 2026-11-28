package com.michael.renvoiappel.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.michael.renvoiappel.data.ForwardingState
import com.michael.renvoiappel.data.ForwardingStore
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
