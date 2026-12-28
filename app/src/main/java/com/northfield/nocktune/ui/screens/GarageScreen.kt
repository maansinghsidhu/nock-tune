package com.northfield.nocktune.ui.screens

import android.content.Context
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.northfield.nocktune.R
import com.northfield.nocktune.domain.BowInput
import com.northfield.nocktune.ui.WorkbenchUiState

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun GarageScreen(
    state: WorkbenchUiState,
    onOpenAiCoach: () -> Unit,
    onOpenPaywall: () -> Unit,
    onSignInGoogle: (Context) -> Unit,
    onSignOut: () -> Unit,
    onSyncCloud: () -> Unit,
    onExportBackupJson: () -> Unit,
    onImportBackupJson: () -> Unit,
    onToggleOutdoorContrast: (Boolean) -> Unit,
    onToggleDynamicColor: (Boolean) -> Unit,
    onSelectBow: (BowInput) -> Unit,
    onAddBow: () -> Unit,
    onEditActiveBow: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val context = LocalContext.current

    LazyColumn(
        modifier = modifier.fillMaxSize().testTag("screen_garage"),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        item {
            Text(text = stringResource(R.string.garage_title), style = MaterialTheme.typography.headlineSmall)
        }
        item {
            ProMembershipCard(isPro = state.isPro, onOpenPaywall = onOpenPaywall)
        }
        item {
            AiCoachCard(onOpenAiCoach = onOpenAiCoach)
        }
        item {
            DisplaySettingsCard(
                outdoorContrast = state.preferences.outdoorHighContrast,
                dynamicColor = state.preferences.dynamicColorEnabled,
                onToggleOutdoorContrast = onToggleOutdoorContrast,
                onToggleDynamicColor = onToggleDynamicColor,
            )
        }
        item {
            CloudSyncCard(
                state = state,
                onSignIn = { onSignInGoogle(context) },
                onSignOut = onSignOut,
                onSyncCloud = onSyncCloud,
            )
        }
        item {
            LocalBackupCard(onExportBackupJson = onExportBackupJson, onImportBackupJson = onImportBackupJson)
        }
        item {
            FlowRow(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                Text(text = stringResource(R.string.garage_bows_title), style = MaterialTheme.typography.titleMedium)
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedButton(onClick = onEditActiveBow, modifier = Modifier.heightIn(min = 48.dp)) {
                        Text(text = stringResource(R.string.btn_edit_bow))
                    }
                    Button(onClick = onAddBow, modifier = Modifier.heightIn(min = 48.dp).testTag("btn_add_bow")) {
                        Text(text = stringResource(R.string.btn_add_bow))
                    }
                }
            }
        }
        items(state.bows, key = { it.id }) { bow ->
            BowSetupRow(bow = bow, selected = bow.id == state.activeBow.id, onSelectBow = onSelectBow)
        }
    }
}

@Composable
private fun ProMembershipCard(isPro: Boolean, onOpenPaywall: () -> Unit) {
    val colors = MaterialTheme.colorScheme
    Card(
        colors = CardDefaults.cardColors(
            containerColor = if (isPro) colors.primaryContainer else colors.surfaceContainer,
        ),
    ) {
        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text(
                text = stringResource(if (isPro) R.string.pro_status_active else R.string.pro_status_free),
                style = MaterialTheme.typography.titleMedium,
                color = if (isPro) colors.onPrimaryContainer else colors.onSurface,
            )
            Button(onClick = onOpenPaywall, modifier = Modifier.heightIn(min = 52.dp).testTag("btn_open_paywall")) {
                Text(text = stringResource(R.string.paywall_title))
            }
        }
    }
}

@Composable
private fun AiCoachCard(onOpenAiCoach: () -> Unit) {
    Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLow)) {
        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text(text = stringResource(R.string.garage_ai_card_title), style = MaterialTheme.typography.titleMedium)
            Text(
                text = stringResource(R.string.garage_ai_card_desc),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            Button(onClick = onOpenAiCoach, modifier = Modifier.heightIn(min = 52.dp).testTag("btn_garage_ai_coach")) {
                Text(text = stringResource(R.string.btn_open_ai_coach))
            }
        }
    }
}

@Composable
private fun DisplaySettingsCard(
    outdoorContrast: Boolean,
    dynamicColor: Boolean,
    onToggleOutdoorContrast: (Boolean) -> Unit,
    onToggleDynamicColor: (Boolean) -> Unit,
) {
    Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLow)) {
        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text(text = stringResource(R.string.garage_display_title), style = MaterialTheme.typography.titleMedium)
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                Text(
                    text = stringResource(R.string.toggle_outdoor_contrast),
                    style = MaterialTheme.typography.bodyMedium,
                    modifier = Modifier.weight(1f),
                )
                Switch(
                    checked = outdoorContrast,
                    onCheckedChange = onToggleOutdoorContrast,
                    modifier = Modifier.testTag("switch_outdoor_contrast"),
                )
            }
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                Text(
                    text = stringResource(R.string.toggle_dynamic_color),
                    style = MaterialTheme.typography.bodyMedium,
                    modifier = Modifier.weight(1f),
                )
                Switch(
                    checked = dynamicColor,
                    onCheckedChange = onToggleDynamicColor,
                    modifier = Modifier.testTag("switch_dynamic_color"),
                )
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun CloudSyncCard(
    state: WorkbenchUiState,
    onSignIn: () -> Unit,
    onSignOut: () -> Unit,
    onSyncCloud: () -> Unit,
) {
    val colors = MaterialTheme.colorScheme
    Card(colors = CardDefaults.cardColors(containerColor = colors.surfaceContainerLow)) {
        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text(text = stringResource(R.string.garage_sync_title), style = MaterialTheme.typography.titleMedium)
            Text(
                text = if (state.cloudSync.isSignedIn) {
                    stringResource(
                        R.string.garage_sync_signed_in,
                        state.cloudSync.userEmail ?: state.cloudSync.userUid.orEmpty(),
                    )
                } else {
                    stringResource(R.string.garage_sync_desc_off)
                },
                style = MaterialTheme.typography.bodySmall,
                color = colors.onSurfaceVariant,
            )
            if (!state.cloudSync.lastMessage.isNullOrBlank()) {
                Text(text = state.cloudSync.lastMessage, style = MaterialTheme.typography.bodySmall, color = colors.primary)
            }
            FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                if (!state.cloudSync.isSignedIn) {
                    OutlinedButton(onClick = onSignIn, modifier = Modifier.heightIn(min = 48.dp)) {
                        Text(text = stringResource(R.string.btn_google_signin))
                    }
                } else {
                    Button(onClick = onSyncCloud, modifier = Modifier.heightIn(min = 48.dp)) {
                        Text(text = stringResource(R.string.btn_sync_cloud))
                    }
                    OutlinedButton(onClick = onSignOut, modifier = Modifier.heightIn(min = 48.dp)) {
                        Text(text = stringResource(R.string.btn_sign_out))
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun LocalBackupCard(
    onExportBackupJson: () -> Unit,
    onImportBackupJson: () -> Unit,
) {
    Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLow)) {
        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text(text = stringResource(R.string.garage_backup_title), style = MaterialTheme.typography.titleMedium)
            FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedButton(
                    onClick = onExportBackupJson,
                    modifier = Modifier.heightIn(min = 48.dp).testTag("btn_export_json"),
                ) {
                    Text(text = stringResource(R.string.btn_export_json))
                }
                OutlinedButton(
                    onClick = onImportBackupJson,
                    modifier = Modifier.heightIn(min = 48.dp).testTag("btn_import_json"),
                ) {
                    Text(text = stringResource(R.string.btn_import_json))
                }
            }
        }
    }
}

@Composable
private fun BowSetupRow(
    bow: BowInput,
    selected: Boolean,
    onSelectBow: (BowInput) -> Unit,
) {
    val colors = MaterialTheme.colorScheme
    Card(
        onClick = { onSelectBow(bow) },
        colors = CardDefaults.cardColors(
            containerColor = if (selected) colors.primaryContainer else colors.surfaceContainerLow,
        ),
    ) {
        Column(modifier = Modifier.fillMaxWidth().padding(14.dp), verticalArrangement = Arrangement.spacedBy(2.dp)) {
            Text(
                text = bow.name,
                style = MaterialTheme.typography.titleSmall,
                color = if (selected) colors.onPrimaryContainer else colors.onSurface,
            )
            Text(
                text = "${bow.bowType.name} · ${bow.drawWeightLbs} lbs @ ${bow.drawLengthIn}\" · ${bow.iboSpeedFps} fps",
                style = MaterialTheme.typography.bodySmall,
                color = if (selected) colors.onPrimaryContainer else colors.onSurfaceVariant,
            )
        }
    }
}
