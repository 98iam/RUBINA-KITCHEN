package com.rubinakitchen.update

import android.content.Intent
import android.net.Uri
import android.provider.Settings
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel

@Composable
fun AppUpdateHost(appKey: String) {
    val context = LocalContext.current
    val controller: AppUpdateController = viewModel(key = "app_update_$appKey")
    val state by controller.state.collectAsState()

    val permissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.StartActivityForResult(),
    ) {
        controller.onPermissionResult()
    }

    LaunchedEffect(appKey) {
        controller.checkForUpdate(appKey)
    }

    when (val current = state) {
        is UpdateUiState.Available -> {
            AlertDialog(
                onDismissRequest = controller::onLater,
                title = { Text("Update available") },
                text = {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text(
                            text = "Version ${current.info.versionName}",
                            style = MaterialTheme.typography.titleSmall,
                        )
                        if (current.info.notes.isNotBlank()) {
                            Text(
                                text = current.info.notes,
                                style = MaterialTheme.typography.bodyMedium,
                            )
                        }
                    }
                },
                confirmButton = {
                    TextButton(onClick = controller::onUpdateClicked) {
                        Text("Update")
                    }
                },
                dismissButton = {
                    TextButton(onClick = controller::onLater) {
                        Text("Later")
                    }
                },
            )
        }

        is UpdateUiState.Downloading -> {
            val progress = current.progress
            val label = if (progress != null) {
                "Downloading update… ${(progress * 100).toInt()}%"
            } else {
                "Downloading update…"
            }
            AlertDialog(
                onDismissRequest = {},
                title = { Text("Updating app") },
                text = {
                    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        Text(text = label, style = MaterialTheme.typography.bodyMedium)
                        if (progress != null) {
                            LinearProgressIndicator(
                                progress = { progress },
                                modifier = Modifier.fillMaxWidth(),
                            )
                        } else {
                            LinearProgressIndicator(modifier = Modifier.fillMaxWidth())
                        }
                    }
                },
                confirmButton = {},
                dismissButton = {
                    TextButton(onClick = controller::onCancelDownload) {
                        Text("Cancel")
                    }
                },
            )
        }

        is UpdateUiState.NeedsInstallPermission -> {
            AlertDialog(
                onDismissRequest = controller::onLater,
                title = { Text("Allow app installs") },
                text = { Text(current.message) },
                confirmButton = {
                    TextButton(
                        onClick = {
                            val intent = Intent(
                                Settings.ACTION_MANAGE_UNKNOWN_APP_SOURCES,
                                Uri.parse("package:${context.packageName}"),
                            )
                            runCatching { permissionLauncher.launch(intent) }
                                .onFailure { controller.onPermissionResult() }
                        },
                    ) {
                        Text("Open settings")
                    }
                },
                dismissButton = {
                    TextButton(onClick = controller::onLater) {
                        Text("Later")
                    }
                },
            )
        }

        is UpdateUiState.Error -> {
            AlertDialog(
                onDismissRequest = controller::onDismissError,
                title = { Text("Update failed") },
                text = { Text(current.message) },
                confirmButton = {
                    TextButton(onClick = controller::onUpdateClicked) {
                        Text("Retry")
                    }
                },
                dismissButton = {
                    TextButton(onClick = controller::onDismissError) {
                        Text("Close")
                    }
                },
            )
        }

        UpdateUiState.Idle,
        is UpdateUiState.ReadyToInstall,
        UpdateUiState.Done,
        -> Unit
    }
}
