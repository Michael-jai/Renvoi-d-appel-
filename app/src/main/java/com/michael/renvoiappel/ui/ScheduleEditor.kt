package com.michael.renvoiappel.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TimePicker
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.rememberTimePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.michael.renvoiappel.domain.ForwardingType
import com.michael.renvoiappel.domain.MmiCodeBuilder
import com.michael.renvoiappel.domain.Schedule
import java.time.DayOfWeek
import java.time.LocalTime
import java.time.format.DateTimeFormatter

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun ScheduleEditor(
    initial: Schedule?,
    defaultNumber: String,
    onCancel: () -> Unit,
    onSave: (Schedule) -> Unit,
    onDelete: (Schedule) -> Unit,
) {
    var type by rememberSaveable { mutableStateOf(initial?.type ?: ForwardingType.UNCONDITIONAL) }
    var number by rememberSaveable { mutableStateOf(initial?.number ?: defaultNumber) }
    var delay by rememberSaveable { mutableIntStateOf(initial?.delay ?: MmiCodeBuilder.DEFAULT_DELAY) }
    var startMin by rememberSaveable { mutableIntStateOf(initial?.start?.let { it.hour * 60 + it.minute } ?: (18 * 60)) }
    var endMin by rememberSaveable { mutableIntStateOf(initial?.end?.let { it.hour * 60 + it.minute } ?: (8 * 60)) }
    var days by rememberSaveable {
        mutableStateOf((initial?.days ?: DayOfWeek.entries.take(5).toSet()).map { it.value })
    }
    var picking by rememberSaveable { mutableStateOf<String?>(null) }

    val normalized = MmiCodeBuilder.normalizeNumber(number)
    val start = LocalTime.of(startMin / 60, startMin % 60)
    val end = LocalTime.of(endMin / 60, endMin % 60)
    val fmt = DateTimeFormatter.ofPattern("HH:mm")

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(if (initial == null) "Nouvelle plage" else "Modifier la plage") },
                navigationIcon = {
                    IconButton(onClick = onCancel) { Icon(Icons.Filled.Close, contentDescription = "Annuler") }
                },
                actions = {
                    if (initial != null) {
                        IconButton(onClick = { onDelete(initial) }) {
                            Icon(Icons.Filled.Delete, contentDescription = "Supprimer")
                        }
                    }
                },
            )
        },
        bottomBar = {
            Button(
                onClick = {
                    onSave(
                        Schedule(
                            id = initial?.id ?: 0,
                            type = type,
                            number = normalized ?: return@Button,
                            delay = delay,
                            start = start,
                            end = end,
                            days = days.map { DayOfWeek.of(it) }.toSet(),
                            enabled = true,
                        ),
                    )
                },
                enabled = normalized != null && days.isNotEmpty(),
                modifier = Modifier.fillMaxWidth().padding(16.dp),
            ) { Text("Enregistrer") }
        },
    ) { padding ->
        Column(
            Modifier.padding(padding).padding(horizontal = 20.dp).verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(20.dp),
        ) {
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                OutlinedButton(onClick = { picking = "start" }, modifier = Modifier.weight(1f)) {
                    Column {
                        Text("Début", style = MaterialTheme.typography.labelMedium)
                        Text(start.format(fmt), style = MaterialTheme.typography.headlineSmall)
                    }
                }
                OutlinedButton(onClick = { picking = "end" }, modifier = Modifier.weight(1f)) {
                    Column {
                        Text("Fin", style = MaterialTheme.typography.labelMedium)
                        Text(end.format(fmt), style = MaterialTheme.typography.headlineSmall)
                    }
                }
            }
            if (!end.isAfter(start)) {
                Text(
                    "La plage se termine le lendemain à ${end.format(fmt)}.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }

            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text("Jours", style = MaterialTheme.typography.labelLarge)
                FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    DayOfWeek.entries.forEach { d ->
                        FilterChip(
                            selected = d.value in days,
                            onClick = { days = if (d.value in days) days - d.value else days + d.value },
                            label = { Text(DAY_LETTERS.getValue(d)) },
                        )
                    }
                }
            }

            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text("Type de renvoi", style = MaterialTheme.typography.labelLarge)
                FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    ForwardingType.entries.forEach { t ->
                        FilterChip(selected = t == type, onClick = { type = t }, label = { Text(t.label) })
                    }
                }
            }

            OutlinedTextField(
                value = number,
                onValueChange = { number = it },
                label = { Text("Numéro de destination") },
                isError = number.isNotBlank() && normalized == null,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                singleLine = true,
                modifier = Modifier.fillMaxWidth(),
            )

            if (type == ForwardingType.NO_REPLY) {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("Délai avant renvoi : $delay secondes", style = MaterialTheme.typography.labelLarge)
                    FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        MmiCodeBuilder.ALLOWED_DELAYS.forEach { d ->
                            FilterChip(selected = d == delay, onClick = { delay = d }, label = { Text("$d") })
                        }
                    }
                }
            }
        }
    }

    picking?.let { which ->
        val initialMin = if (which == "start") startMin else endMin
        val state = rememberTimePickerState(initialHour = initialMin / 60, initialMinute = initialMin % 60, is24Hour = true)
        AlertDialog(
            onDismissRequest = { picking = null },
            confirmButton = {
                TextButton(onClick = {
                    val m = state.hour * 60 + state.minute
                    if (which == "start") startMin = m else endMin = m
                    picking = null
                }) { Text("OK") }
            },
            dismissButton = { TextButton(onClick = { picking = null }) { Text("Annuler") } },
            text = { TimePicker(state = state) },
        )
    }
}
