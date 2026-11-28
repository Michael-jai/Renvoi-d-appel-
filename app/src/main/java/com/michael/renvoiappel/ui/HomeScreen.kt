package com.michael.renvoiappel.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.DateRange
import androidx.compose.material3.Icon
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.AssistChip
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.michael.renvoiappel.data.ForwardingState
import com.michael.renvoiappel.domain.ForwardingType

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeScreen(
    state: ForwardingState,
    scheduleCount: Int,
    onActivate: (ForwardingType) -> Unit,
    onDeactivate: (ForwardingType) -> Unit,
    onQuery: (ForwardingType) -> Unit,
    onDeactivateAll: () -> Unit,
    onSchedules: () -> Unit,
) {
    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Renvoi d'appel") },
                actions = {
                    TextButton(onClick = onSchedules) {
                        Icon(Icons.Filled.DateRange, contentDescription = null)
                        Spacer(Modifier.width(6.dp))
                        Text(if (scheduleCount > 0) "Programmé ($scheduleCount)" else "Programmer")
                    }
                },
            )
        },
        bottomBar = {
            OutlinedButton(
                onClick = onDeactivateAll,
                colors = ButtonDefaults.outlinedButtonColors(contentColor = MaterialTheme.colorScheme.error),
                modifier = Modifier.fillMaxWidth().padding(16.dp),
            ) { Text("Tout désactiver") }
        },
    ) { padding ->
        LazyColumn(
            contentPadding = padding,
            verticalArrangement = Arrangement.spacedBy(10.dp),
            modifier = Modifier.padding(horizontal = 16.dp),
        ) {
            items(ForwardingType.entries) { type ->
                ForwardingCard(
                    type = type,
                    activeNumber = state.activeNumbers[type],
                    delay = state.noReplyDelay,
                    onActivate = { onActivate(type) },
                    onDeactivate = { onDeactivate(type) },
                    onQuery = { onQuery(type) },
                )
            }
            item {
                Text(
                    "L'état affiché est le dernier connu. Touchez « Vérifier » pour interroger l'opérateur.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(4.dp),
                )
            }
        }
    }
}

@Composable
private fun ForwardingCard(
    type: ForwardingType,
    activeNumber: String?,
    delay: Int,
    onActivate: () -> Unit,
    onDeactivate: () -> Unit,
    onQuery: () -> Unit,
) {
    Card(modifier = Modifier.fillMaxWidth()) {
        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Column(Modifier.weight(1f)) {
                    Text(type.label, style = MaterialTheme.typography.titleMedium)
                    val subtitle = if (type == ForwardingType.NO_REPLY) "Après $delay s sans décrocher" else type.description
                    Text(subtitle, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
                if (activeNumber != null) {
                    AssistChip(onClick = {}, label = { Text("Actif") })
                }
            }
            if (activeNumber != null) {
                Text("Vers $activeNumber", style = MaterialTheme.typography.bodyMedium)
            }
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                if (activeNumber == null) {
                    Button(onClick = onActivate) { Text("Activer") }
                } else {
                    OutlinedButton(onClick = onDeactivate) { Text("Désactiver") }
                    OutlinedButton(onClick = onActivate) { Text("Modifier") }
                }
                Spacer(Modifier.weight(1f))
                TextButton(onClick = onQuery) { Text("Vérifier") }
            }
        }
    }
}
