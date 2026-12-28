package com.northfield.nocktune.ui.screens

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
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Remove
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilledTonalIconButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Slider
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.northfield.nocktune.R
import com.northfield.nocktune.domain.ArrowInput
import com.northfield.nocktune.domain.ArrowTelemetry
import com.northfield.nocktune.domain.SpineMatchStatus
import com.northfield.nocktune.ui.WorkbenchUiState
import com.northfield.nocktune.ui.components.ArrowBalanceBeamCanvas
import java.util.Locale

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun ArrowLabScreen(
    state: WorkbenchUiState,
    onUpdateArrow: ((ArrowInput) -> ArrowInput) -> Unit,
    onLoadArrow: (ArrowInput) -> Unit,
    onSaveArrow: () -> Unit,
    onSaveNewCopy: () -> Unit,
    onDeleteArrow: (String) -> Unit,
    onCompareBuilds: () -> Unit,
    onExportCsv: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val arrow = state.draftArrow
    val colors = MaterialTheme.colorScheme

    LazyColumn(
        modifier = modifier.fillMaxSize().testTag("screen_arrow_lab"),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        item {
            Text(text = stringResource(R.string.arrow_lab_title), style = MaterialTheme.typography.headlineSmall)
        }
        item {
            ArrowBalanceBeamCanvas(arrow = arrow, telemetry = state.telemetry)
        }
        item {
            TelemetryGrid(telemetry = state.telemetry)
        }
        item {
            ArrowInputsCard(arrow = arrow, onUpdateArrow = onUpdateArrow)
        }
        item {
            FlowRow(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                Button(onClick = onSaveArrow, modifier = Modifier.heightIn(min = 52.dp).testTag("btn_save_arrow")) {
                    Text(text = stringResource(R.string.btn_save_arrow))
                }
                OutlinedButton(
                    onClick = onSaveNewCopy,
                    modifier = Modifier.heightIn(min = 52.dp).testTag("btn_save_arrow_copy"),
                ) {
                    Text(text = stringResource(R.string.btn_save_copy))
                }
                OutlinedButton(
                    onClick = onCompareBuilds,
                    modifier = Modifier.heightIn(min = 52.dp).testTag("btn_compare_builds"),
                ) {
                    Text(text = stringResource(R.string.btn_compare_builds))
                }
                OutlinedButton(
                    onClick = onExportCsv,
                    modifier = Modifier.heightIn(min = 52.dp).testTag("btn_export_arrow_csv"),
                ) {
                    Text(text = stringResource(R.string.btn_export_csv))
                }
            }
        }
        item {
            Text(text = stringResource(R.string.saved_builds_title), style = MaterialTheme.typography.titleMedium)
        }
        if (state.savedArrows.isEmpty()) {
            item {
                Card(colors = CardDefaults.cardColors(containerColor = colors.surfaceContainer)) {
                    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Text(text = stringResource(R.string.empty_builds_title), style = MaterialTheme.typography.titleSmall)
                        Text(text = stringResource(R.string.empty_builds_body), style = MaterialTheme.typography.bodySmall)
                    }
                }
            }
        } else {
            items(state.savedArrows, key = { it.id }) { saved ->
                SavedArrowRow(
                    saved = saved,
                    isSelected = saved.id == arrow.id,
                    canDelete = state.savedArrows.size > 1,
                    onLoadArrow = onLoadArrow,
                    onDeleteArrow = onDeleteArrow,
                )
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun TelemetryGrid(telemetry: ArrowTelemetry) {
    val maxCols = if (LocalDensity.current.fontScale >= 1.3f) 2 else 3
    FlowRow(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp),
        maxItemsInEachRow = maxCols,
    ) {
        TelemetryTile(
            label = stringResource(R.string.metric_foc),
            value = "${String.format(Locale.US, "%.1f", telemetry.focPercent)}%",
            tag = "txt_foc_value",
            modifier = Modifier.weight(1f),
        )
        TelemetryTile(
            label = stringResource(R.string.metric_total_gr),
            value = "${String.format(Locale.US, "%.0f", telemetry.totalGrains)} ${stringResource(R.string.unit_gr)}",
            tag = "txt_total_grains",
            modifier = Modifier.weight(1f),
        )
        TelemetryTile(
            label = stringResource(R.string.metric_est_fps),
            value = "${String.format(Locale.US, "%.0f", telemetry.estSpeedFps)} ${stringResource(R.string.unit_fps)}",
            tag = "txt_est_fps",
            modifier = Modifier.weight(1f),
        )
        TelemetryTile(
            label = stringResource(R.string.metric_ke),
            value = "${String.format(Locale.US, "%.1f", telemetry.kineticEnergyFtLb)} ${stringResource(R.string.unit_ftlb)}",
            tag = "txt_ke_value",
            modifier = Modifier.weight(1f),
        )
        TelemetryTile(
            label = stringResource(R.string.metric_momentum),
            value = String.format(Locale.US, "%.2f", telemetry.momentumSlugFtS),
            tag = "txt_momentum_value",
            modifier = Modifier.weight(1f),
        )
        val spineLabel = when (telemetry.spineMatchStatus) {
            SpineMatchStatus.STIFF -> stringResource(R.string.spine_stiff, telemetry.recommendedSpine)
            SpineMatchStatus.OPTIMAL -> stringResource(R.string.spine_optimal, telemetry.recommendedSpine)
            SpineMatchStatus.WEAK -> stringResource(R.string.spine_weak, telemetry.recommendedSpine)
        }
        TelemetryTile(
            label = stringResource(R.string.metric_spine_match),
            value = spineLabel,
            tag = "txt_spine_status",
            modifier = Modifier.weight(1f),
        )
    }
}

@Composable
private fun ArrowInputsCard(
    arrow: ArrowInput,
    onUpdateArrow: ((ArrowInput) -> ArrowInput) -> Unit,
) {
    Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLow)) {
        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            OutlinedTextField(
                value = arrow.name,
                onValueChange = { next -> onUpdateArrow { it.copy(name = next) } },
                label = { Text(stringResource(R.string.label_arrow_name)) },
                singleLine = true,
                modifier = Modifier.fillMaxWidth().testTag("input_arrow_name"),
            )
            StepperRow(
                label = stringResource(R.string.label_point_grains),
                valueText = "${arrow.pointGrains.toInt()} ${stringResource(R.string.unit_gr)}",
                minusTag = "btn_point_minus",
                plusTag = "btn_point_plus",
                onMinus = { onUpdateArrow { it.copy(pointGrains = (it.pointGrains - 25.0).coerceAtLeast(50.0)) } },
                onPlus = { onUpdateArrow { it.copy(pointGrains = (it.pointGrains + 25.0).coerceAtMost(350.0)) } },
            )
            StepperRow(
                label = stringResource(R.string.label_insert_grains),
                valueText = "${arrow.insertGrains.toInt()} ${stringResource(R.string.unit_gr)}",
                minusTag = "btn_insert_minus",
                plusTag = "btn_insert_plus",
                onMinus = { onUpdateArrow { it.copy(insertGrains = (it.insertGrains - 10.0).coerceAtLeast(0.0)) } },
                onPlus = { onUpdateArrow { it.copy(insertGrains = (it.insertGrains + 10.0).coerceAtMost(200.0)) } },
            )
            StepperRow(
                label = stringResource(R.string.label_shaft_spine),
                valueText = arrow.shaftSpine.toString(),
                minusTag = "btn_spine_minus",
                plusTag = "btn_spine_plus",
                onMinus = { onUpdateArrow { it.copy(shaftSpine = (it.shaftSpine - 50).coerceAtLeast(200)) } },
                onPlus = { onUpdateArrow { it.copy(shaftSpine = (it.shaftSpine + 50).coerceAtMost(700)) } },
            )
            Column {
                val lenStr = String.format(Locale.US, "%.1f", arrow.shaftLengthIn)
                Text(
                    text = "${stringResource(R.string.label_shaft_length)}: $lenStr ${stringResource(R.string.unit_in)}",
                    style = MaterialTheme.typography.labelLarge,
                )
                Slider(
                    value = arrow.shaftLengthIn.toFloat(),
                    onValueChange = { v -> onUpdateArrow { it.copy(shaftLengthIn = (v * 2f).toInt() / 2.0) } },
                    valueRange = 23f..33f,
                )
            }
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                Text(
                    text = stringResource(R.string.label_auto_balance),
                    style = MaterialTheme.typography.bodyMedium,
                    modifier = Modifier.weight(1f),
                )
                Switch(
                    checked = arrow.useAutoBalance,
                    onCheckedChange = { checked -> onUpdateArrow { it.copy(useAutoBalance = checked) } },
                )
            }
            if (!arrow.useAutoBalance) {
                Column {
                    val balStr = String.format(Locale.US, "%.2f", arrow.manualBalanceFromNockIn)
                    Text(
                        text = "${stringResource(R.string.label_manual_balance)}: $balStr ${stringResource(R.string.unit_in)}",
                        style = MaterialTheme.typography.labelLarge,
                    )
                    Slider(
                        value = arrow.manualBalanceFromNockIn.toFloat(),
                        onValueChange = { v -> onUpdateArrow { it.copy(manualBalanceFromNockIn = v.toDouble()) } },
                        valueRange = 10f..arrow.shaftLengthIn.toFloat(),
                    )
                }
            }
        }
    }
}

@Composable
private fun SavedArrowRow(
    saved: ArrowInput,
    isSelected: Boolean,
    canDelete: Boolean,
    onLoadArrow: (ArrowInput) -> Unit,
    onDeleteArrow: (String) -> Unit,
) {
    val colors = MaterialTheme.colorScheme
    Card(
        onClick = { onLoadArrow(saved) },
        colors = CardDefaults.cardColors(
            containerColor = if (isSelected) colors.primaryContainer else colors.surfaceContainerLow,
        ),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 14.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = saved.name,
                    style = MaterialTheme.typography.titleSmall,
                    color = if (isSelected) colors.onPrimaryContainer else colors.onSurface,
                )
                Text(
                    text = "${saved.shaftSpine} · ${saved.pointGrains.toInt()}gr pt · ${saved.shaftLengthIn}\"",
                    style = MaterialTheme.typography.bodySmall,
                    color = if (isSelected) colors.onPrimaryContainer else colors.onSurfaceVariant,
                )
            }
            if (canDelete) {
                IconButton(onClick = { onDeleteArrow(saved.id) }, modifier = Modifier.heightIn(min = 48.dp)) {
                    Icon(Icons.Filled.Delete, contentDescription = stringResource(R.string.btn_delete))
                }
            }
        }
    }
}

@Composable
private fun TelemetryTile(
    label: String,
    value: String,
    tag: String,
    modifier: Modifier = Modifier,
) {
    Surface(
        modifier = modifier.heightIn(min = 66.dp).testTag(tag),
        shape = MaterialTheme.shapes.medium,
        color = MaterialTheme.colorScheme.surfaceContainer,
    ) {
        Column(modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp), verticalArrangement = Arrangement.spacedBy(2.dp)) {
            Text(text = label, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            Text(text = value, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
        }
    }
}

@Composable
private fun StepperRow(
    label: String,
    valueText: String,
    minusTag: String,
    plusTag: String,
    onMinus: () -> Unit,
    onPlus: () -> Unit,
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween,
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(text = label, style = MaterialTheme.typography.bodyMedium)
            Text(text = valueText, style = MaterialTheme.typography.titleSmall, color = MaterialTheme.colorScheme.primary)
        }
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            FilledTonalIconButton(onClick = onMinus, modifier = Modifier.heightIn(min = 52.dp).testTag(minusTag)) {
                Icon(Icons.Filled.Remove, contentDescription = label)
            }
            FilledTonalIconButton(onClick = onPlus, modifier = Modifier.heightIn(min = 52.dp).testTag(plusTag)) {
                Icon(Icons.Filled.Add, contentDescription = label)
            }
        }
    }
}
