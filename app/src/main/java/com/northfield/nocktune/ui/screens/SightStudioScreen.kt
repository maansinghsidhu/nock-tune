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
import androidx.compose.material.icons.filled.Print
import androidx.compose.material.icons.filled.Remove
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilledTonalIconButton
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.northfield.nocktune.R
import com.northfield.nocktune.domain.ColdWeatherPreset
import com.northfield.nocktune.ui.WorkbenchUiState
import com.northfield.nocktune.ui.components.SightTapeScaleCanvas
import java.util.Locale

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun SightStudioScreen(
    state: WorkbenchUiState,
    onUpdateCalibration: (Double, Double, Boolean, ColdWeatherPreset, Boolean) -> Unit,
    onPrintPdf: () -> Unit,
    onExportTapeCsv: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val anchor = state.sightAnchor
    val colors = MaterialTheme.colorScheme
    val unitLabel = if (anchor.unitIsMeters) {
        stringResource(R.string.unit_m)
    } else {
        stringResource(R.string.unit_yd)
    }

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .testTag("screen_sight_studio"),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        item {
            Text(
                text = stringResource(R.string.sight_studio_title),
                style = MaterialTheme.typography.headlineSmall,
            )
        }

        item {
            SightTapeScaleCanvas(
                ticks = state.sightTicks,
                unitLabel = unitLabel,
            )
        }

        item {
            Card(colors = CardDefaults.cardColors(containerColor = colors.surfaceContainerLow)) {
                Column(
                    modifier = Modifier.padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        FilterChip(
                            selected = !anchor.unitIsMeters,
                            onClick = {
                                onUpdateCalibration(
                                    anchor.mark20YdMm,
                                    anchor.mark60YdMm,
                                    false,
                                    anchor.coldPreset,
                                    anchor.coldDropEnabled,
                                )
                            },
                            label = { Text(stringResource(R.string.sight_unit_yards)) },
                            modifier = Modifier.testTag("chip_unit_yards"),
                        )
                        FilterChip(
                            selected = anchor.unitIsMeters,
                            onClick = {
                                onUpdateCalibration(
                                    anchor.mark20YdMm,
                                    anchor.mark60YdMm,
                                    true,
                                    anchor.coldPreset,
                                    anchor.coldDropEnabled,
                                )
                            },
                            label = { Text(stringResource(R.string.sight_unit_meters)) },
                            modifier = Modifier.testTag("chip_unit_meters"),
                        )
                    }

                    AnchorStepper(
                        label = stringResource(
                            if (anchor.unitIsMeters) R.string.sight_anchor_18m else R.string.sight_anchor_20yd,
                        ),
                        valueMm = anchor.mark20YdMm,
                        minusTag = "btn_anchor20_minus",
                        plusTag = "btn_anchor20_plus",
                        onDelta = { delta ->
                            onUpdateCalibration(
                                anchor.mark20YdMm + delta,
                                anchor.mark60YdMm,
                                anchor.unitIsMeters,
                                anchor.coldPreset,
                                anchor.coldDropEnabled,
                            )
                        },
                    )

                    AnchorStepper(
                        label = stringResource(
                            if (anchor.unitIsMeters) R.string.sight_anchor_55m else R.string.sight_anchor_60yd,
                        ),
                        valueMm = anchor.mark60YdMm,
                        minusTag = "btn_anchor60_minus",
                        plusTag = "btn_anchor60_plus",
                        onDelta = { delta ->
                            onUpdateCalibration(
                                anchor.mark20YdMm,
                                anchor.mark60YdMm + delta,
                                anchor.unitIsMeters,
                                anchor.coldPreset,
                                anchor.coldDropEnabled,
                            )
                        },
                    )

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween,
                    ) {
                        Text(
                            text = stringResource(R.string.sight_cold_drop),
                            style = MaterialTheme.typography.bodyMedium,
                            modifier = Modifier.weight(1f),
                        )
                        Switch(
                            checked = anchor.coldDropEnabled,
                            onCheckedChange = { enabled ->
                                onUpdateCalibration(
                                    anchor.mark20YdMm,
                                    anchor.mark60YdMm,
                                    anchor.unitIsMeters,
                                    anchor.coldPreset,
                                    enabled,
                                )
                            },
                            modifier = Modifier.testTag("switch_cold_drop"),
                        )
                    }

                    if (anchor.coldDropEnabled) {
                        FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            ColdWeatherPreset.entries.forEach { preset ->
                                val resId = when (preset) {
                                    ColdWeatherPreset.STANDARD_70F -> R.string.cold_preset_70
                                    ColdWeatherPreset.CHILLY_40F -> R.string.cold_preset_40
                                    ColdWeatherPreset.FREEZING_15F -> R.string.cold_preset_15
                                }
                                FilterChip(
                                    selected = anchor.coldPreset == preset,
                                    onClick = {
                                        onUpdateCalibration(
                                            anchor.mark20YdMm,
                                            anchor.mark60YdMm,
                                            anchor.unitIsMeters,
                                            preset,
                                            true,
                                        )
                                    },
                                    label = { Text(stringResource(resId)) },
                                )
                            }
                        }
                    }
                }
            }
        }

        item {
            FlowRow(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                Button(
                    onClick = onPrintPdf,
                    modifier = Modifier
                        .heightIn(min = 52.dp)
                        .testTag("btn_print_pdf"),
                ) {
                    Icon(
                        imageVector = Icons.Filled.Print,
                        contentDescription = null,
                        modifier = Modifier.padding(end = 6.dp),
                    )
                    Text(text = stringResource(R.string.btn_print_pdf))
                }
                OutlinedButton(
                    onClick = onExportTapeCsv,
                    modifier = Modifier
                        .heightIn(min = 52.dp)
                        .testTag("btn_export_tape_csv"),
                ) {
                    Text(text = stringResource(R.string.btn_export_tape_csv))
                }
            }
            if (!state.isPro) {
                Text(
                    text = stringResource(R.string.pro_lock_print_note),
                    style = MaterialTheme.typography.bodySmall,
                    color = colors.secondary,
                    modifier = Modifier.padding(top = 6.dp),
                )
            }
        }

        item {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 8.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                Text(
                    text = stringResource(R.string.tape_col_dist),
                    style = MaterialTheme.typography.labelLarge,
                    modifier = Modifier.weight(1f),
                )
                Text(
                    text = stringResource(R.string.tape_col_drop),
                    style = MaterialTheme.typography.labelLarge,
                    modifier = Modifier.weight(1f),
                )
                Text(
                    text = stringResource(R.string.tape_col_gap),
                    style = MaterialTheme.typography.labelLarge,
                    modifier = Modifier.weight(1f),
                )
            }
            HorizontalDivider(modifier = Modifier.padding(top = 4.dp))
        }

        items(state.sightTicks.filter { it.distance % 5 == 0 || it.distance == state.sightTicks.first().distance }) { tick ->
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 8.dp, vertical = 6.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                Text(
                    text = "${tick.distance} $unitLabel",
                    style = MaterialTheme.typography.bodyMedium,
                    fontWeight = if (tick.distance % 10 == 0) FontWeight.Bold else FontWeight.Normal,
                    modifier = Modifier.weight(1f),
                )
                Text(
                    text = String.format(Locale.US, "%.1f", tick.dropFromAnchorMm),
                    style = MaterialTheme.typography.bodyMedium,
                    modifier = Modifier.weight(1f),
                )
                Text(
                    text = "+${String.format(Locale.US, "%.2f", tick.gapFromPrevMm)}",
                    style = MaterialTheme.typography.bodySmall,
                    color = colors.onSurfaceVariant,
                    modifier = Modifier.weight(1f),
                )
            }
            HorizontalDivider(color = colors.outlineVariant)
        }
    }
}

@Composable
private fun AnchorStepper(
    label: String,
    valueMm: Double,
    minusTag: String,
    plusTag: String,
    onDelta: (Double) -> Unit,
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween,
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(text = label, style = MaterialTheme.typography.bodyMedium)
            Text(
                text = "${String.format(Locale.US, "%.1f", valueMm)} ${stringResource(R.string.unit_mm)}",
                style = MaterialTheme.typography.titleSmall,
                color = MaterialTheme.colorScheme.primary,
            )
        }
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            FilledTonalIconButton(
                onClick = { onDelta(-2.0) },
                modifier = Modifier
                    .heightIn(min = 52.dp)
                    .testTag(minusTag),
            ) {
                Icon(Icons.Filled.Remove, contentDescription = label)
            }
            FilledTonalIconButton(
                onClick = { onDelta(2.0) },
                modifier = Modifier
                    .heightIn(min = 52.dp)
                    .testTag(plusTag),
            ) {
                Icon(Icons.Filled.Add, contentDescription = label)
            }
        }
    }
}
