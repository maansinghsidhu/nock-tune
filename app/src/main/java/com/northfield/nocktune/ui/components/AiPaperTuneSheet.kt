package com.northfield.nocktune.ui.components

import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.testTagsAsResourceId
import androidx.compose.ui.unit.dp
import com.northfield.nocktune.R
import com.northfield.nocktune.data.ai.PaperTuneDiagnosis
import com.northfield.nocktune.data.ai.TearPatternPreset

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun AiPaperTuneSheet(
    isLoading: Boolean,
    diagnosis: PaperTuneDiagnosis?,
    onRunDiagnosis: (Uri?, TearPatternPreset) -> Unit,
    onDismiss: () -> Unit,
) {
    var selectedPattern by rememberSaveable { mutableStateOf(TearPatternPreset.NOCK_RIGHT) }
    var selectedImageUriString by rememberSaveable { mutableStateOf<String?>(null) }

    val photoPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia(),
    ) { uri ->
        selectedImageUriString = uri?.toString()
    }

    ModalBottomSheet(onDismissRequest = onDismiss) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .semantics { testTagsAsResourceId = true }
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp, vertical = 12.dp)
                .testTag("sheet_ai_paper_tune"),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Text(
                text = stringResource(R.string.ai_sheet_title),
                style = MaterialTheme.typography.headlineSmall,
            )

            OutlinedButton(
                onClick = {
                    photoPickerLauncher.launch(
                        PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly),
                    )
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 48.dp)
                    .testTag("btn_ai_pick_photo"),
            ) {
                Text(
                    text = if (selectedImageUriString != null) {
                        stringResource(R.string.ai_photo_attached)
                    } else {
                        stringResource(R.string.ai_pick_photo)
                    },
                )
            }

            Text(
                text = stringResource(R.string.ai_select_pattern),
                style = MaterialTheme.typography.labelLarge,
            )

            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                TearPatternPreset.entries.forEach { preset ->
                    val labelRes = when (preset) {
                        TearPatternPreset.NOCK_HIGH -> R.string.pattern_nock_high
                        TearPatternPreset.NOCK_LOW -> R.string.pattern_nock_low
                        TearPatternPreset.NOCK_LEFT -> R.string.pattern_nock_left
                        TearPatternPreset.NOCK_RIGHT -> R.string.pattern_nock_right
                        TearPatternPreset.BULLET_HOLE -> R.string.pattern_bullet
                    }
                    FilterChip(
                        selected = selectedPattern == preset,
                        onClick = { selectedPattern = preset },
                        label = { Text(text = stringResource(labelRes)) },
                        modifier = Modifier.testTag("chip_tear_${preset.code.lowercase()}"),
                    )
                }
            }

            Button(
                onClick = {
                    val uri = selectedImageUriString?.let { Uri.parse(it) }
                    onRunDiagnosis(uri, selectedPattern)
                },
                enabled = !isLoading,
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 52.dp)
                    .testTag("btn_run_ai_diagnosis"),
            ) {
                if (isLoading) {
                    CircularProgressIndicator(
                        modifier = Modifier.height(20.dp),
                        strokeWidth = 2.dp,
                    )
                } else {
                    Text(text = stringResource(R.string.btn_run_ai_coach))
                }
            }

            if (diagnosis != null) {
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("card_ai_diagnosis_result"),
                    colors = CardDefaults.cardColors(
                        containerColor = MaterialTheme.colorScheme.surfaceContainer,
                    ),
                ) {
                    Column(
                        modifier = Modifier.padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        Text(
                            text = "${diagnosis.tearDirection} • ${diagnosis.severity}",
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.primary,
                        )
                        Text(
                            text = stringResource(R.string.ai_rest_label),
                            style = MaterialTheme.typography.labelLarge,
                        )
                        Text(
                            text = diagnosis.restAdjustment,
                            style = MaterialTheme.typography.bodyMedium,
                        )
                        Text(
                            text = stringResource(R.string.ai_cam_label),
                            style = MaterialTheme.typography.labelLarge,
                        )
                        Text(
                            text = diagnosis.camOrBraceGuidance,
                            style = MaterialTheme.typography.bodyMedium,
                        )
                        Text(
                            text = stringResource(R.string.ai_broadhead_label),
                            style = MaterialTheme.typography.labelLarge,
                        )
                        Text(
                            text = diagnosis.broadheadBiasSummary,
                            style = MaterialTheme.typography.bodyMedium,
                        )
                        Text(
                            text = if (diagnosis.isOfflineFallback) {
                                stringResource(R.string.ai_source_offline)
                            } else {
                                stringResource(R.string.ai_source_gemini)
                            },
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.End,
            ) {
                TextButton(
                    onClick = onDismiss,
                    modifier = Modifier.heightIn(min = 48.dp),
                ) {
                    Text(text = stringResource(R.string.btn_close))
                }
            }
            Spacer(modifier = Modifier.height(12.dp))
        }
    }
}
