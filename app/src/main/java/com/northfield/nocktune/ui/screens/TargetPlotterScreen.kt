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
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowLeft
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.KeyboardArrowUp
import androidx.compose.material.icons.filled.Remove
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.FilledTonalIconButton
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.northfield.nocktune.R
import com.northfield.nocktune.domain.TargetFaceType
import com.northfield.nocktune.ui.WorkbenchUiState
import com.northfield.nocktune.ui.components.TargetFacePlotCanvas
import java.util.Locale

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun TargetPlotterScreen(
    state: WorkbenchUiState,
    onSelectFace: (TargetFaceType) -> Unit,
    onChangeDistance: (Int) -> Unit,
    onPlotShot: (Double, Double) -> Unit,
    onUndoShot: () -> Unit,
    onClearShots: () -> Unit,
    onSaveSession: () -> Unit,
    onDeleteSession: (String) -> Unit,
    onOpenAiCoach: () -> Unit,
    modifier: Modifier = Modifier,
) {
    var zoom by rememberSaveable { mutableFloatStateOf(1f) }
    var panX by rememberSaveable { mutableFloatStateOf(0f) }
    var panY by rememberSaveable { mutableFloatStateOf(0f) }
    var reticleXIn by rememberSaveable { mutableFloatStateOf(0.8f) }
    var reticleYIn by rememberSaveable { mutableFloatStateOf(-0.6f) }

    val colors = MaterialTheme.colorScheme
    val analysis = state.groupAnalysis

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .testTag("screen_target_plotter"),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        item {
            Text(
                text = stringResource(R.string.target_title),
                style = MaterialTheme.typography.headlineSmall,
            )
        }

        item {
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                TargetFaceType.entries.forEach { face ->
                    val labelRes = when (face) {
                        TargetFaceType.WA_10_RING -> R.string.face_wa_10
                        TargetFaceType.NFAA_5_SPOT -> R.string.face_nfaa_5
                        TargetFaceType.VEGAS_3_RING -> R.string.face_vegas_3
                    }
                    FilterChip(
                        selected = state.targetFace == face,
                        onClick = { onSelectFace(face) },
                        label = { Text(stringResource(labelRes)) },
                        modifier = Modifier.testTag("chip_face_${face.name.lowercase()}"),
                    )
                }
            }
        }

        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    FilledTonalIconButton(
                        onClick = { onChangeDistance(state.targetDistanceYards - 5) },
                        modifier = Modifier.heightIn(min = 48.dp),
                    ) {
                        Icon(Icons.Filled.Remove, contentDescription = null)
                    }
                    Text(
                        text = stringResource(
                            R.string.target_distance_label,
                            state.targetDistanceYards,
                            stringResource(R.string.unit_yd),
                        ),
                        style = MaterialTheme.typography.titleSmall,
                    )
                    FilledTonalIconButton(
                        onClick = { onChangeDistance(state.targetDistanceYards + 5) },
                        modifier = Modifier.heightIn(min = 48.dp),
                    ) {
                        Icon(Icons.Filled.Add, contentDescription = null)
                    }
                }

                OutlinedButton(
                    onClick = {
                        zoom = 1f
                        panX = 0f
                        panY = 0f
                    },
                    modifier = Modifier.heightIn(min = 48.dp),
                ) {
                    Text(
                        text = "${stringResource(R.string.btn_reset_zoom)} (${String.format(Locale.US, "%.1f", zoom)}x)",
                    )
                }
            }
        }

        item {
            Card(colors = CardDefaults.cardColors(containerColor = colors.surfaceContainerLow)) {
                Column(modifier = Modifier.padding(10.dp)) {
                    TargetFacePlotCanvas(
                        faceType = state.targetFace,
                        impacts = state.currentImpacts,
                        analysis = analysis,
                        zoom = zoom,
                        panOffset = Offset(panX, panY),
                        reticleXIn = reticleXIn,
                        reticleYIn = reticleYIn,
                        onTransform = { zoomDelta, panDelta ->
                            zoom = (zoom * zoomDelta).coerceIn(1f, 3.5f)
                            panX = (panX + panDelta.x).coerceIn(-240f, 240f)
                            panY = (panY + panDelta.y).coerceIn(-240f, 240f)
                        },
                        onTapImpact = { xIn, yIn ->
                            reticleXIn = xIn.toFloat()
                            reticleYIn = yIn.toFloat()
                            onPlotShot(xIn, yIn)
                        },
                    )
                    Text(
                        text = stringResource(R.string.target_hint_tap),
                        style = MaterialTheme.typography.bodySmall,
                        color = colors.onSurfaceVariant,
                        modifier = Modifier.padding(top = 6.dp),
                    )

                    // Accessible Reticle Nudge + Plot Shot Controls
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(top = 8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween,
                    ) {
                        Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                            FilledTonalIconButton(
                                onClick = { reticleXIn = (reticleXIn - 0.5f).coerceIn(-7.5f, 7.5f) },
                                modifier = Modifier
                                    .heightIn(min = 48.dp)
                                    .testTag("btn_nudge_left"),
                            ) {
                                Icon(
                                    Icons.AutoMirrored.Filled.KeyboardArrowLeft,
                                    contentDescription = stringResource(R.string.cd_nudge_left),
                                )
                            }
                            FilledTonalIconButton(
                                onClick = { reticleYIn = (reticleYIn - 0.5f).coerceIn(-7.5f, 7.5f) },
                                modifier = Modifier
                                    .heightIn(min = 48.dp)
                                    .testTag("btn_nudge_up"),
                            ) {
                                Icon(
                                    Icons.Filled.KeyboardArrowUp,
                                    contentDescription = stringResource(R.string.cd_nudge_up),
                                )
                            }
                            FilledTonalIconButton(
                                onClick = { reticleYIn = (reticleYIn + 0.5f).coerceIn(-7.5f, 7.5f) },
                                modifier = Modifier
                                    .heightIn(min = 48.dp)
                                    .testTag("btn_nudge_down"),
                            ) {
                                Icon(
                                    Icons.Filled.KeyboardArrowDown,
                                    contentDescription = stringResource(R.string.cd_nudge_down),
                                )
                            }
                            FilledTonalIconButton(
                                onClick = { reticleXIn = (reticleXIn + 0.5f).coerceIn(-7.5f, 7.5f) },
                                modifier = Modifier
                                    .heightIn(min = 48.dp)
                                    .testTag("btn_nudge_right"),
                            ) {
                                Icon(
                                    Icons.AutoMirrored.Filled.KeyboardArrowRight,
                                    contentDescription = stringResource(R.string.cd_nudge_right),
                                )
                            }
                        }

                        Button(
                            onClick = { onPlotShot(reticleXIn.toDouble(), reticleYIn.toDouble()) },
                            modifier = Modifier
                                .heightIn(min = 52.dp)
                                .testTag("btn_plot_shot"),
                        ) {
                            Text(text = stringResource(R.string.btn_plot_center))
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
                maxItemsInEachRow = 3,
            ) {
                GroupMetricCard(
                    label = stringResource(R.string.stat_shots),
                    value = "${analysis.shotCount} (${analysis.xCount}X)",
                    tag = "txt_group_shots",
                    modifier = Modifier.weight(1f),
                )
                GroupMetricCard(
                    label = stringResource(R.string.stat_score),
                    value = analysis.totalScore.toString(),
                    tag = "txt_group_score",
                    modifier = Modifier.weight(1f),
                )
                GroupMetricCard(
                    label = stringResource(R.string.stat_mean_radius),
                    value = "${String.format(Locale.US, "%.2f", analysis.meanRadiusIn)}\"",
                    tag = "txt_group_radius",
                    modifier = Modifier.weight(1f),
                )
            }
        }

        item {
            Card(colors = CardDefaults.cardColors(containerColor = colors.surfaceContainer)) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(12.dp)
                        .testTag("card_sight_correction"),
                    verticalArrangement = Arrangement.spacedBy(4.dp),
                ) {
                    Text(
                        text = stringResource(R.string.sight_correction_title),
                        style = MaterialTheme.typography.titleSmall,
                    )
                    if (analysis.shotCount == 0 || (analysis.windageClicks == 0 && analysis.elevationClicks == 0)) {
                        Text(
                            text = stringResource(R.string.sight_centered),
                            style = MaterialTheme.typography.bodyMedium,
                            color = colors.primary,
                        )
                    } else {
                        val wText = if (analysis.windageMovesRight) {
                            stringResource(R.string.sight_click_right, analysis.windageClicks)
                        } else {
                            stringResource(R.string.sight_click_left, analysis.windageClicks)
                        }
                        val eText = if (analysis.elevationMovesUp) {
                            stringResource(R.string.sight_click_up, analysis.elevationClicks)
                        } else {
                            stringResource(R.string.sight_click_down, analysis.elevationClicks)
                        }
                        Text(
                            text = "$wText · $eText",
                            style = MaterialTheme.typography.titleMedium,
                            color = colors.secondary,
                        )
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
                OutlinedButton(
                    onClick = onUndoShot,
                    enabled = state.currentImpacts.isNotEmpty(),
                    modifier = Modifier
                        .heightIn(min = 52.dp)
                        .testTag("btn_undo_shot"),
                ) {
                    Text(text = stringResource(R.string.btn_undo_shot))
                }
                OutlinedButton(
                    onClick = onClearShots,
                    enabled = state.currentImpacts.isNotEmpty(),
                    modifier = Modifier
                        .heightIn(min = 52.dp)
                        .testTag("btn_clear_shots"),
                ) {
                    Text(text = stringResource(R.string.btn_clear_shots))
                }
                Button(
                    onClick = onSaveSession,
                    enabled = state.currentImpacts.isNotEmpty(),
                    modifier = Modifier
                        .heightIn(min = 52.dp)
                        .testTag("btn_save_session"),
                ) {
                    Text(text = stringResource(R.string.btn_save_session))
                }
                FilledTonalButton(
                    onClick = onOpenAiCoach,
                    modifier = Modifier
                        .heightIn(min = 52.dp)
                        .testTag("btn_open_ai_coach"),
                ) {
                    Text(text = stringResource(R.string.btn_open_ai_coach))
                }
            }
        }

        item {
            Text(
                text = stringResource(R.string.sessions_history_title),
                style = MaterialTheme.typography.titleMedium,
            )
        }

        if (state.savedSessions.isEmpty()) {
            item {
                Card(colors = CardDefaults.cardColors(containerColor = colors.surfaceContainer)) {
                    Column(
                        modifier = Modifier.padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(4.dp),
                    ) {
                        Text(
                            text = stringResource(R.string.empty_sessions_title),
                            style = MaterialTheme.typography.titleSmall,
                        )
                        Text(
                            text = stringResource(R.string.empty_sessions_body),
                            style = MaterialTheme.typography.bodySmall,
                        )
                    }
                }
            }
        } else {
            items(state.savedSessions, key = { it.id }) { session ->
                Card(
                    colors = CardDefaults.cardColors(containerColor = colors.surfaceContainerLow),
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 14.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween,
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = stringResource(
                                    R.string.session_row_title,
                                    session.distanceYards,
                                    session.analysis.shotCount,
                                    session.analysis.totalScore,
                                ),
                                style = MaterialTheme.typography.titleSmall,
                            )
                            Text(
                                text = stringResource(
                                    R.string.session_row_metrics,
                                    String.format(Locale.US, "%.2f", session.analysis.meanRadiusIn),
                                    String.format(Locale.US, "%.2f", session.analysis.extremeSpreadIn),
                                ),
                                style = MaterialTheme.typography.bodySmall,
                                color = colors.onSurfaceVariant,
                            )
                        }
                        IconButton(
                            onClick = { onDeleteSession(session.id) },
                            modifier = Modifier.heightIn(min = 48.dp),
                        ) {
                            Icon(Icons.Filled.Delete, contentDescription = stringResource(R.string.btn_delete))
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun GroupMetricCard(
    label: String,
    value: String,
    tag: String,
    modifier: Modifier = Modifier,
) {
    Surface(
        modifier = modifier
            .heightIn(min = 62.dp)
            .testTag(tag),
        shape = MaterialTheme.shapes.medium,
        color = MaterialTheme.colorScheme.surfaceContainer,
    ) {
        Column(
            modifier = Modifier.padding(10.dp),
            verticalArrangement = Arrangement.spacedBy(2.dp),
        ) {
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            Text(
                text = value,
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.Bold,
            )
        }
    }
}
