package com.michael.renvoiappel.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Add
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExtendedFloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.michael.renvoiappel.domain.Schedule
import java.time.DayOfWeek
import java.time.format.DateTimeFormatter

private val HHMM = DateTimeFormatter.ofPattern("HH:mm")

val DAY_LETTERS = mapOf(
    DayOfWeek.MONDAY to "L", DayOfWeek.TUESDAY to "Ma", DayOfWeek.WEDNESDAY to "Me",
    DayOfWeek.THURSDAY to "J", DayOfWeek.FRIDAY to "V", DayOfWeek.SATURDAY to "S", DayOfWeek.SUNDAY to "D",
)

fun daysLabel(days: Set<DayOfWeek>): String = when {
    days.size == 7 -> "Tous les jours"
    days == DayOfWeek.entries.take(5).toSet() -> "Du lundi au vendredi"
    days == setOf(DayOfWeek.SATURDAY, DayOfWeek.SUNDAY) -> "Le week-end"
    else -> DayOfWeek.entries.filter { it in days }.joinToString(" ") { DAY_LETTERS.getValue(it) }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SchedulesScreen(
    schedules: List<Schedule>,
    exactAlarmsAllowed: Boolean,
    onBack: () -> Unit,
    onAdd: () -> Unit,
    onEdit: (Schedule) -> Unit,
    onToggle: (Schedule, Boolean) -> Unit,
    onAllowExactAlarms: () -> Unit,
) {
    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Renvois programmés") },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Retour")
                    }
                },
            )
        },
        floatingActionButton = {
            ExtendedFloatingActionButton(
                onClick = onAdd,
                icon = { Icon(Icons.Filled.Add, contentDescription = null) },
                text = { Text("Nouvelle plage") },
            )
        },
    ) { padding ->
        LazyColumn(
            contentPadding = padding,
            verticalArrangement = Arrangement.spacedBy(10.dp),
            modifier = Modifier.padding(horizontal = 16.dp),
        ) {
            if (!exactAlarmsAllowed) {
                item {
                    Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.secondaryContainer)) {
                        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            Text("Heures approximatives", style = MaterialTheme.typography.titleSmall)
                            Text(
                                "Sans l'autorisation « Alarmes et rappels », le renvoi peut se déclencher " +
                                    "jusqu'à 5 minutes après l'heure prévue.",
                                style = MaterialTheme.typography.bodyMedium,
                            )
                            TextButton(onClick = onAllowExactAlarms) { Text("Autoriser") }
                        }
                    }
                }
            }
            if (schedules.isEmpty()) {
                item {
                    Text(
                        "Aucune plage. Créez-en une pour activer un renvoi automatiquement, " +
                            "par exemple le soir et le week-end.",
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.padding(vertical = 24.dp),
                    )
                }
            }
            items(schedules.sortedBy { it.start }, key = { it.id }) { s ->
                Card(onClick = { onEdit(s) }, modifier = Modifier.fillMaxWidth()) {
                    Row(Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
                        Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                            Text(
                                "${s.start.format(HHMM)} → ${s.end.format(HHMM)}",
                                style = MaterialTheme.typography.headlineSmall,
                            )
                            Text(daysLabel(s.days), style = MaterialTheme.typography.bodyMedium)
                            Text(
                                "${s.type.label} vers ${s.number}",
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                        Switch(checked = s.enabled, onCheckedChange = { onToggle(s, it) })
                    }
                }
            }
        }
    }
}
