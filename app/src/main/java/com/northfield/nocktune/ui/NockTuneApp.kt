package com.northfield.nocktune.ui

import android.content.Context
import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Build
import androidx.compose.material.icons.filled.CenterFocusStrong
import androidx.compose.material.icons.filled.Straighten
import androidx.compose.material.icons.filled.Tune
import androidx.compose.material.icons.filled.WbSunny
import androidx.compose.material3.AssistChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.ExperimentalComposeUiApi
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.testTagsAsResourceId
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.northfield.nocktune.R
import com.northfield.nocktune.domain.BowInput
import com.northfield.nocktune.ui.components.AiPaperTuneSheet
import com.northfield.nocktune.ui.components.BowEditorDialog
import com.northfield.nocktune.ui.components.CompareBuildsDialog
import com.northfield.nocktune.ui.components.ProPaywallSheet
import com.northfield.nocktune.ui.screens.ArrowLabScreen
import com.northfield.nocktune.ui.screens.GarageScreen
import com.northfield.nocktune.ui.screens.SightStudioScreen
import com.northfield.nocktune.ui.screens.TargetPlotterScreen
import com.northfield.nocktune.ui.theme.NockTuneTheme
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.util.Locale

@OptIn(ExperimentalComposeUiApi::class)
@Composable
fun NockTuneApp(
    viewModel: NockTuneViewModel,
    initialRoute: String? = null,
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val snackbarHostState = remember { SnackbarHostState() }
    val context = LocalContext.current
    val scope = rememberCoroutineScope()

    var currentStation by rememberSaveable {
        mutableStateOf(
            NockTuneStation.entries.firstOrNull { it.route == initialRoute }
                ?: NockTuneStation.ARROW_LAB,
        )
    }
    var pendingExportContent by rememberSaveable { mutableStateOf<String?>(null) }

    val exportCsvLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.CreateDocument("text/csv"),
    ) { uri ->
        val content = pendingExportContent
        if (uri != null && content != null) {
            scope.launch {
                val res = writeTextToUri(context, uri, content)
                snackbarHostState.showSnackbar(
                    res.fold(
                        onSuccess = { context.getString(R.string.msg_export_ok) },
                        onFailure = { err -> err.localizedMessage ?: "Export failed" },
                    ),
                )
            }
        }
    }
    val exportJsonLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.CreateDocument("application/json"),
    ) { uri ->
        val content = pendingExportContent
        if (uri != null && content != null) {
            scope.launch {
                val res = writeTextToUri(context, uri, content)
                snackbarHostState.showSnackbar(
                    res.fold(
                        onSuccess = { context.getString(R.string.msg_export_ok) },
                        onFailure = { err -> err.localizedMessage ?: "Export failed" },
                    ),
                )
            }
        }
    }
    val importJsonLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument(),
    ) { uri ->
        if (uri != null) viewModel.importBackupJson(uri)
    }

    LaunchedEffect(Unit) {
        viewModel.messages.collect { msg -> snackbarHostState.showSnackbar(msg) }
    }

    NockTuneTheme(
        outdoorHighContrast = state.preferences.outdoorHighContrast,
        dynamicColor = state.preferences.dynamicColorEnabled,
    ) {
        Scaffold(
            modifier = Modifier.fillMaxSize().semantics { testTagsAsResourceId = true },
            snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
            topBar = {
                ActiveRigHeaderBar(
                    bowName = state.activeBow.name,
                    focPercent = state.telemetry.focPercent,
                    isPro = state.isPro,
                    sunMode = state.preferences.outdoorHighContrast,
                    onToggleSunMode = { viewModel.toggleOutdoorHighContrast(!state.preferences.outdoorHighContrast) },
                    onOpenPaywall = viewModel::openPaywall,
                    onSwitchBow = { currentStation = NockTuneStation.GARAGE },
                )
            },
            bottomBar = {
                NockTuneBottomBar(
                    currentStation = currentStation,
                    onSelectStation = { currentStation = it },
                )
            },
        ) { innerPadding ->
            StationContent(
                currentStation = currentStation,
                state = state,
                viewModel = viewModel,
                onExportCsv = { filename, text ->
                    pendingExportContent = text
                    exportCsvLauncher.launch(filename)
                },
                onExportJson = {
                    pendingExportContent = viewModel.buildBackupJson()
                    exportJsonLauncher.launch("nocktune-backup.json")
                },
                onImportJson = { importJsonLauncher.launch(arrayOf("application/json", "text/plain")) },
                modifier = Modifier.padding(innerPadding),
            )
        }
        NockTuneOverlays(state = state, viewModel = viewModel)
    }
}

@Composable
private fun StationContent(
    currentStation: NockTuneStation,
    state: WorkbenchUiState,
    viewModel: NockTuneViewModel,
    onExportCsv: (String, String) -> Unit,
    onExportJson: () -> Unit,
    onImportJson: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val context = LocalContext.current
    when (currentStation) {
        NockTuneStation.ARROW_LAB -> ArrowLabScreen(
            state = state,
            onUpdateArrow = viewModel::updateDraftArrow,
            onLoadArrow = viewModel::loadArrowIntoWorkbench,
            onSaveArrow = viewModel::saveDraftArrow,
            onSaveNewCopy = viewModel::saveNewArrowCopy,
            onDeleteArrow = viewModel::deleteArrow,
            onCompareBuilds = viewModel::openCompareBuilds,
            onExportCsv = { onExportCsv("nocktune-arrows.csv", viewModel.buildArrowCsv()) },
            modifier = modifier,
        )
        NockTuneStation.TARGET_PLOTTER -> TargetPlotterScreen(
            state = state,
            onSelectFace = viewModel::setTargetFace,
            onChangeDistance = viewModel::setTargetDistance,
            onPlotShot = viewModel::plotShot,
            onUndoShot = viewModel::undoLastShot,
            onClearShots = viewModel::clearShots,
            onSaveSession = viewModel::saveTargetSession,
            onDeleteSession = viewModel::deleteSession,
            onOpenAiCoach = viewModel::openAiCoach,
            modifier = modifier,
        )
        NockTuneStation.SIGHT_STUDIO -> SightStudioScreen(
            state = state,
            onUpdateCalibration = viewModel::updateSightCalibration,
            onPrintPdf = { viewModel.printSightTapePdf(context) },
            onExportTapeCsv = { onExportCsv("nocktune-sight-tape.csv", viewModel.buildSightTapeCsv()) },
            modifier = modifier,
        )
        NockTuneStation.GARAGE -> GarageScreen(
            state = state,
            onOpenAiCoach = viewModel::openAiCoach,
            onOpenPaywall = viewModel::openPaywall,
            onSignInGoogle = viewModel::signInWithGoogle,
            onSignOut = viewModel::signOut,
            onSyncCloud = viewModel::syncCloudBackup,
            onExportBackupJson = onExportJson,
            onImportBackupJson = onImportJson,
            onToggleOutdoorContrast = viewModel::toggleOutdoorHighContrast,
            onToggleDynamicColor = viewModel::toggleDynamicColor,
            onSelectBow = viewModel::selectActiveBow,
            onAddBow = {
                viewModel.openBowEditor(
                    BowInput(id = "bow-${System.currentTimeMillis()}", name = "Hunting Setup"),
                )
            },
            onEditActiveBow = { viewModel.openBowEditor(state.activeBow) },
            modifier = modifier,
        )
    }
}

@Composable
private fun NockTuneOverlays(state: WorkbenchUiState, viewModel: NockTuneViewModel) {
    if (state.showPaywall) {
        ProPaywallSheet(
            billingState = state.billing,
            onSelectPlan = viewModel::purchasePlan,
            onRestorePurchases = viewModel::restorePurchases,
            onToggleProPreview = viewModel::setProPreviewEnabled,
            onDismiss = viewModel::closePaywall,
        )
    }
    if (state.showAiSheet) {
        AiPaperTuneSheet(
            isLoading = state.aiLoading,
            diagnosis = state.aiDiagnosis,
            onRunDiagnosis = viewModel::runAiPaperTune,
            onDismiss = viewModel::closeAiCoach,
        )
    }
    if (state.showCompareDialog) {
        CompareBuildsDialog(
            bow = state.activeBow,
            builds = state.savedArrows,
            onDismiss = viewModel::closeCompareBuilds,
        )
    }
    val editingBow = state.editingBow
    if (editingBow != null) {
        BowEditorDialog(
            initialBow = editingBow,
            onSave = viewModel::saveBow,
            onDismiss = { viewModel.openBowEditor(null) },
        )
    }
}

@Composable
private fun NockTuneBottomBar(
    currentStation: NockTuneStation,
    onSelectStation: (NockTuneStation) -> Unit,
) {
    NavigationBar {
        NavTabItem(
            selected = currentStation == NockTuneStation.ARROW_LAB,
            label = stringResource(R.string.nav_arrow_lab),
            icon = Icons.Filled.Tune,
            tag = "nav_arrow_lab",
            onClick = { onSelectStation(NockTuneStation.ARROW_LAB) },
        )
        NavTabItem(
            selected = currentStation == NockTuneStation.TARGET_PLOTTER,
            label = stringResource(R.string.nav_target_plotter),
            icon = Icons.Filled.CenterFocusStrong,
            tag = "nav_target_plotter",
            onClick = { onSelectStation(NockTuneStation.TARGET_PLOTTER) },
        )
        NavTabItem(
            selected = currentStation == NockTuneStation.SIGHT_STUDIO,
            label = stringResource(R.string.nav_sight_studio),
            icon = Icons.Filled.Straighten,
            tag = "nav_sight_studio",
            onClick = { onSelectStation(NockTuneStation.SIGHT_STUDIO) },
        )
        NavTabItem(
            selected = currentStation == NockTuneStation.GARAGE,
            label = stringResource(R.string.nav_garage),
            icon = Icons.Filled.Build,
            tag = "nav_garage",
            onClick = { onSelectStation(NockTuneStation.GARAGE) },
        )
    }
}

@Composable
private fun ActiveRigHeaderBar(
    bowName: String,
    focPercent: Double,
    isPro: Boolean,
    sunMode: Boolean,
    onToggleSunMode: () -> Unit,
    onOpenPaywall: () -> Unit,
    onSwitchBow: () -> Unit,
) {
    Surface(color = MaterialTheme.colorScheme.surfaceContainerLow, tonalElevation = 2.dp) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .statusBarsPadding()
                .padding(horizontal = 14.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            Column(modifier = Modifier.weight(1f).padding(end = 8.dp)) {
                Text(
                    text = stringResource(R.string.app_name),
                    style = MaterialTheme.typography.titleLarge,
                    color = MaterialTheme.colorScheme.primary,
                )
                Text(
                    text = "$bowName · ${String.format(Locale.US, "%.1f", focPercent)}% FOC",
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                )
            }
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                IconButton(
                    onClick = onToggleSunMode,
                    modifier = Modifier.heightIn(min = 48.dp).testTag("btn_header_sun_mode"),
                ) {
                    Icon(
                        imageVector = Icons.Filled.WbSunny,
                        contentDescription = stringResource(R.string.cd_toggle_sun_mode),
                        tint = if (sunMode) MaterialTheme.colorScheme.secondary else MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
                AssistChip(
                    onClick = onOpenPaywall,
                    label = {
                        Text(
                            text = stringResource(if (isPro) R.string.badge_pro else R.string.badge_free),
                            maxLines = 1,
                            softWrap = false,
                        )
                    },
                    modifier = Modifier.heightIn(min = 48.dp).testTag("chip_header_tier"),
                )
                IconButton(
                    onClick = onSwitchBow,
                    modifier = Modifier.heightIn(min = 48.dp).testTag("btn_header_garage"),
                ) {
                    Icon(
                        imageVector = Icons.Filled.Build,
                        contentDescription = stringResource(R.string.cd_switch_bow),
                    )
                }
            }
        }
    }
}

@Composable
private fun androidx.compose.foundation.layout.RowScope.NavTabItem(
    selected: Boolean,
    label: String,
    icon: ImageVector,
    tag: String,
    onClick: () -> Unit,
) {
    NavigationBarItem(
        selected = selected,
        onClick = onClick,
        icon = { Icon(imageVector = icon, contentDescription = label) },
        label = { Text(text = label, maxLines = 2, textAlign = TextAlign.Center, overflow = TextOverflow.Ellipsis) },
        modifier = Modifier.testTag(tag),
    )
}

private suspend fun writeTextToUri(context: Context, uri: Uri, content: String): Result<Unit> =
    withContext(Dispatchers.IO) {
        runCatching {
            val stream = checkNotNull(context.contentResolver.openOutputStream(uri)) {
                "Unable to open destination file"
            }
            stream.use { out ->
                out.write(content.toByteArray(Charsets.UTF_8))
            }
        }
    }
