package com.michael.renvoiappel.ui

import android.Manifest
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.michael.renvoiappel.domain.ForwardingType

@Composable
fun RenvoiApp(vm: ForwardingViewModel = viewModel()) {
    val state by vm.state.collectAsStateWithLifecycle()
    var editing by rememberSaveable { mutableStateOf<ForwardingType?>(null) }
    var askedPermission by rememberSaveable { mutableStateOf(false) }
    var pending by remember { mutableStateOf<(() -> Unit)?>(null) }
    var showExplanation by remember { mutableStateOf(false) }

    val launcher = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) {
        // Accordée ou non, on exécute : sans permission, le clavier s'ouvre pré-rempli.
        pending?.invoke()
        pending = null
    }

    fun run(action: () -> Unit) {
        if (vm.gateway.hasCallPermission() || askedPermission) {
            action()
        } else {
            pending = action
            showExplanation = true
        }
    }

    val current = editing
    if (current == null) {
        HomeScreen(
            state = state,
            onActivate = { editing = it },
            onDeactivate = { t -> run { vm.deactivate(t) } },
            onQuery = { t -> run { vm.query(t) } },
            onDeactivateAll = { run { vm.deactivateAll() } },
        )
    } else {
        BackHandler { editing = null }
        ActivateScreen(
            type = current,
            initialNumber = state.activeNumbers[current] ?: state.recentNumbers.lastOrNull().orEmpty(),
            initialDelay = state.noReplyDelay,
            recentNumbers = state.recentNumbers,
            onBack = { editing = null },
            onConfirm = { number, delay ->
                run { vm.activate(current, number, delay) }
                editing = null
            },
        )
    }

    if (showExplanation) {
        PermissionDialog(
            onContinue = {
                showExplanation = false
                askedPermission = true
                launcher.launch(Manifest.permission.CALL_PHONE)
            },
            onLater = {
                showExplanation = false
                askedPermission = true
                pending?.invoke()
                pending = null
            },
            onDismiss = { showExplanation = false; pending = null },
        )
    }
}

@Composable
fun PermissionDialog(onContinue: () -> Unit, onLater: () -> Unit, onDismiss: () -> Unit) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Autoriser les appels ?") },
        text = {
            Text(
                "Pour activer un renvoi, l'app envoie un code court à votre opérateur, " +
                    "comme si vous le composiez vous-même. Elle n'appelle personne d'autre " +
                    "et ne lit pas votre journal d'appels.\n\nSans cette autorisation, le code " +
                    "s'ouvre dans le clavier et vous appuyez sur Appeler."
            )
        },
        confirmButton = { TextButton(onClick = onContinue) { Text("Continuer") } },
        dismissButton = { TextButton(onClick = onLater) { Text("Plus tard") } },
    )
}
