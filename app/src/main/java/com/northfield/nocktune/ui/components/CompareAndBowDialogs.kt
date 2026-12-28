package com.northfield.nocktune.ui.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.ExperimentalComposeUiApi
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.testTagsAsResourceId
import androidx.compose.ui.unit.dp
import com.northfield.nocktune.R
import com.northfield.nocktune.domain.ArrowInput
import com.northfield.nocktune.domain.ArrowTelemetry
import com.northfield.nocktune.domain.BallisticsEngine
import com.northfield.nocktune.domain.BowInput
import com.northfield.nocktune.domain.BowType
import java.util.Locale

@OptIn(ExperimentalComposeUiApi::class)
@Composable
fun CompareBuildsDialog(
    bow: BowInput,
    builds: List<ArrowInput>,
    onDismiss: () -> Unit,
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        modifier = Modifier.semantics { testTagsAsResourceId = true },
        title = {
            Text(
                text = stringResource(R.string.compare_title),
                modifier = Modifier.semantics { testTagsAsResourceId = true },
            )
        },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .semantics { testTagsAsResourceId = true }
                    .verticalScroll(rememberScrollState())
                    .testTag("dialog_compare_builds"),
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                builds.forEach { arrow ->
                    val t: ArrowTelemetry = BallisticsEngine.computeArrowTelemetry(bow, arrow)
                    Card(
                        colors = CardDefaults.cardColors(
                            containerColor = MaterialTheme.colorScheme.surfaceContainerLow,
                        ),
                    ) {
                        Column(
                            modifier = Modifier.padding(10.dp),
                            verticalArrangement = Arrangement.spacedBy(4.dp),
                        ) {
                            Text(
                                text = arrow.name,
                                style = MaterialTheme.typography.titleSmall,
                            )
                            Text(
                                text = "${String.format(Locale.US, "%.0f", t.totalGrains)} gr · " +
                                    "${String.format(Locale.US, "%.1f", t.focPercent)}% FOC · " +
                                    "${String.format(Locale.US, "%.0f", t.estSpeedFps)} fps · " +
                                    "${String.format(Locale.US, "%.1f", t.kineticEnergyFtLb)} ft·lb",
                                style = MaterialTheme.typography.bodySmall,
                            )
                            Text(
                                text = "${arrow.shaftSpine} spine · ${t.spineMatchStatus.name}",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.primary,
                            )
                        }
                    }
                }
            }
        },
        confirmButton = {
            TextButton(
                onClick = onDismiss,
                modifier = Modifier
                    .semantics { testTagsAsResourceId = true }
                    .heightIn(min = 48.dp)
                    .testTag("btn_close_compare"),
            ) {
                Text(text = stringResource(R.string.btn_close))
            }
        },
    )
}

@OptIn(ExperimentalLayoutApi::class, ExperimentalComposeUiApi::class)
@Composable
fun BowEditorDialog(
    initialBow: BowInput,
    onSave: (BowInput) -> Unit,
    onDismiss: () -> Unit,
) {
    var name by rememberSaveable { mutableStateOf(initialBow.name) }
    var bowType by rememberSaveable { mutableStateOf(initialBow.bowType) }
    var drawWeightText by rememberSaveable { mutableStateOf(initialBow.drawWeightLbs.toString()) }
    var drawLengthText by rememberSaveable { mutableStateOf(initialBow.drawLengthIn.toString()) }
    var iboSpeedText by rememberSaveable { mutableStateOf(initialBow.iboSpeedFps.toString()) }
    var braceHeightText by rememberSaveable { mutableStateOf(initialBow.braceHeightIn.toString()) }
    var sightRadiusText by rememberSaveable { mutableStateOf(initialBow.sightRadiusIn.toString()) }
    var clicksText by rememberSaveable { mutableStateOf(initialBow.clicksPerInchAt20Yd.toString()) }

    AlertDialog(
        onDismissRequest = onDismiss,
        modifier = Modifier.semantics { testTagsAsResourceId = true },
        title = {
            Text(
                text = stringResource(R.string.bow_editor_title),
                modifier = Modifier.semantics { testTagsAsResourceId = true },
            )
        },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .semantics { testTagsAsResourceId = true }
                    .verticalScroll(rememberScrollState())
                    .testTag("dialog_bow_editor"),
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it },
                    label = { Text(stringResource(R.string.bow_name_label)) },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth(),
                )
                FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    BowType.entries.forEach { t ->
                        val labelId = when (t) {
                            BowType.COMPOUND -> R.string.bow_type_compound
                            BowType.RECURVE -> R.string.bow_type_recurve
                            BowType.LONGBOW -> R.string.bow_type_longbow
                        }
                        FilterChip(
                            selected = bowType == t,
                            onClick = { bowType = t },
                            label = { Text(stringResource(labelId)) },
                        )
                    }
                }
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = drawWeightText,
                        onValueChange = { drawWeightText = it },
                        label = { Text(stringResource(R.string.label_draw_weight)) },
                        singleLine = true,
                        modifier = Modifier.weight(1f),
                    )
                    OutlinedTextField(
                        value = drawLengthText,
                        onValueChange = { drawLengthText = it },
                        label = { Text(stringResource(R.string.label_draw_length)) },
                        singleLine = true,
                        modifier = Modifier.weight(1f),
                    )
                }
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = iboSpeedText,
                        onValueChange = { iboSpeedText = it },
                        label = { Text(stringResource(R.string.label_ibo_speed)) },
                        singleLine = true,
                        modifier = Modifier.weight(1f),
                    )
                    OutlinedTextField(
                        value = braceHeightText,
                        onValueChange = { braceHeightText = it },
                        label = { Text(stringResource(R.string.bow_brace_label)) },
                        singleLine = true,
                        modifier = Modifier.weight(1f),
                    )
                }
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = sightRadiusText,
                        onValueChange = { sightRadiusText = it },
                        label = { Text(stringResource(R.string.bow_sight_radius_label)) },
                        singleLine = true,
                        modifier = Modifier.weight(1f),
                    )
                    OutlinedTextField(
                        value = clicksText,
                        onValueChange = { clicksText = it },
                        label = { Text(stringResource(R.string.bow_clicks_label)) },
                        singleLine = true,
                        modifier = Modifier.weight(1f),
                    )
                }
            }
        },
        confirmButton = {
            TextButton(
                onClick = {
                    onSave(
                        initialBow.copy(
                            name = name.trim().ifBlank { initialBow.name },
                            bowType = bowType,
                            drawWeightLbs = drawWeightText.toDoubleOrNull()?.coerceIn(15.0, 100.0)
                                ?: initialBow.drawWeightLbs,
                            drawLengthIn = drawLengthText.toDoubleOrNull()?.coerceIn(22.0, 34.0)
                                ?: initialBow.drawLengthIn,
                            iboSpeedFps = iboSpeedText.toDoubleOrNull()?.coerceIn(140.0, 380.0)
                                ?: initialBow.iboSpeedFps,
                            braceHeightIn = braceHeightText.toDoubleOrNull()?.coerceIn(4.5, 9.5)
                                ?: initialBow.braceHeightIn,
                            sightRadiusIn = sightRadiusText.toDoubleOrNull()?.coerceIn(18.0, 36.0)
                                ?: initialBow.sightRadiusIn,
                            clicksPerInchAt20Yd = clicksText.toIntOrNull()?.coerceIn(4, 60)
                                ?: initialBow.clicksPerInchAt20Yd,
                        ),
                    )
                },
                modifier = Modifier
                    .semantics { testTagsAsResourceId = true }
                    .heightIn(min = 48.dp)
                    .testTag("btn_save_bow_dialog"),
            ) {
                Text(text = stringResource(R.string.btn_save))
            }
        },
        dismissButton = {
            TextButton(
                onClick = onDismiss,
                modifier = Modifier
                    .semantics { testTagsAsResourceId = true }
                    .heightIn(min = 48.dp),
            ) {
                Text(text = stringResource(R.string.btn_cancel))
            }
        },
    )
}
