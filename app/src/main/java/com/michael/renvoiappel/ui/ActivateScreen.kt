package com.michael.renvoiappel.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SuggestionChip
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.michael.renvoiappel.domain.ForwardingType
import com.michael.renvoiappel.domain.MmiCodeBuilder

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun ActivateScreen(
    type: ForwardingType,
    initialNumber: String,
    initialDelay: Int,
    recentNumbers: List<String>,
    onBack: () -> Unit,
    onConfirm: (number: String, delay: Int) -> Unit,
) {
    var number by rememberSaveable { mutableStateOf(initialNumber) }
    var delay by rememberSaveable { mutableIntStateOf(initialDelay) }
    val normalized = MmiCodeBuilder.normalizeNumber(number)
    val code = normalized?.let { MmiCodeBuilder.activate(type, it, delay) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(type.label) },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Retour")
                    }
                },
            )
        },
        bottomBar = {
            Button(
                onClick = { onConfirm(number, delay) },
                enabled = normalized != null,
                modifier = Modifier.fillMaxWidth().padding(16.dp),
            ) { Text("Activer le renvoi") }
        },
    ) { padding ->
        Column(
            Modifier.padding(padding).padding(horizontal = 20.dp),
            verticalArrangement = Arrangement.spacedBy(20.dp),
        ) {
            Text(type.description, color = MaterialTheme.colorScheme.onSurfaceVariant)

            OutlinedTextField(
                value = number,
                onValueChange = { number = it },
                label = { Text("Numéro de destination") },
                isError = number.isNotBlank() && normalized == null,
                supportingText = { if (number.isNotBlank() && normalized == null) Text("Numéro invalide") },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                singleLine = true,
                modifier = Modifier.fillMaxWidth(),
            )

            if (recentNumbers.isNotEmpty()) {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("Numéros récents", style = MaterialTheme.typography.labelLarge)
                    FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        recentNumbers.forEach { n ->
                            SuggestionChip(onClick = { number = n }, label = { Text(n) })
                        }
                    }
                }
            }

            if (type == ForwardingType.NO_REPLY) {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("Délai avant renvoi : $delay secondes", style = MaterialTheme.typography.labelLarge)
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        MmiCodeBuilder.ALLOWED_DELAYS.forEach { d ->
                            FilterChip(selected = d == delay, onClick = { delay = d }, label = { Text("$d") })
                        }
                    }
                }
            }

            if (code != null) {
                Surface(
                    color = MaterialTheme.colorScheme.surfaceVariant,
                    shape = MaterialTheme.shapes.medium,
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Column(Modifier.padding(14.dp)) {
                        Text("Code envoyé à l'opérateur", style = MaterialTheme.typography.labelMedium)
                        Text(code, fontFamily = FontFamily.Monospace)
                    }
                }
            }

            Text(
                "Votre opérateur confirme dans une fenêtre système.",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }
}
