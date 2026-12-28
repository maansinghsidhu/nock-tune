package com.northfield.nocktune.ui

import android.app.Activity
import android.app.Application
import android.content.Context
import android.net.Uri
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.viewModelScope
import com.northfield.nocktune.R
import com.northfield.nocktune.data.ai.PaperTuneCoach
import com.northfield.nocktune.data.ai.PaperTuneDiagnosis
import com.northfield.nocktune.data.ai.TearPatternPreset
import com.northfield.nocktune.data.billing.AppTier
import com.northfield.nocktune.data.billing.BillingUiState
import com.northfield.nocktune.data.billing.PlayBillingManager
import com.northfield.nocktune.data.billing.ProPlan
import com.northfield.nocktune.data.local.AppPreferences
import com.northfield.nocktune.data.local.ArrowBuildEntity
import com.northfield.nocktune.data.local.BowSetupEntity
import com.northfield.nocktune.data.local.NockTuneDatabase
import com.northfield.nocktune.data.local.PaperTuneLogEntity
import com.northfield.nocktune.data.local.PreferencesRepository
import com.northfield.nocktune.data.local.TargetSessionEntity
import com.northfield.nocktune.data.sync.CloudSyncRepository
import com.northfield.nocktune.data.sync.CloudSyncStatus
import com.northfield.nocktune.domain.ArrowImpact
import com.northfield.nocktune.domain.ArrowInput
import com.northfield.nocktune.domain.ArrowTelemetry
import com.northfield.nocktune.domain.BallisticsEngine
import com.northfield.nocktune.domain.BowInput
import com.northfield.nocktune.domain.BowType
import com.northfield.nocktune.domain.ColdWeatherPreset
import com.northfield.nocktune.domain.CsvSanitizer
import com.northfield.nocktune.domain.GroupAnalysis
import com.northfield.nocktune.domain.NockTuneBackupPayload
import com.northfield.nocktune.domain.SavedTargetSession
import com.northfield.nocktune.domain.SightAnchorConfig
import com.northfield.nocktune.domain.SightTickMark
import com.northfield.nocktune.domain.TargetFaceType
import com.northfield.nocktune.print.SightTapePrintLauncher
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import kotlinx.serialization.Serializable
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json

enum class NockTuneStation(val route: String) {
    ARROW_LAB("arrow_lab"),
    TARGET_PLOTTER("target_plotter"),
    SIGHT_STUDIO("sight_studio"),
    GARAGE("garage"),
}

data class WorkbenchUiState(
    val bows: List<BowInput> = defaultBows(),
    val activeBow: BowInput = defaultBows().first(),
    val savedArrows: List<ArrowInput> = defaultArrows(),
    val draftArrow: ArrowInput = defaultArrows().first(),
    val telemetry: ArrowTelemetry = BallisticsEngine.computeArrowTelemetry(
        defaultBows().first(),
        defaultArrows().first(),
    ),
    val sightAnchor: SightAnchorConfig = SightAnchorConfig(),
    val sightTicks: List<SightTickMark> = BallisticsEngine.generateSightTape(
        SightAnchorConfig(),
        BallisticsEngine.computeArrowTelemetry(defaultBows().first(), defaultArrows().first()),
        defaultBows().first(),
    ),
    val targetFace: TargetFaceType = TargetFaceType.WA_10_RING,
    val targetDistanceYards: Int = 20,
    val currentImpacts: List<ArrowImpact> = emptyList(),
    val groupAnalysis: GroupAnalysis = BallisticsEngine.analyzeGroup(emptyList(), 20, 20),
    val savedSessions: List<SavedTargetSession> = emptyList(),
    val preferences: AppPreferences = AppPreferences(),
    val billing: BillingUiState = BillingUiState(),
    val cloudSync: CloudSyncStatus = CloudSyncStatus(),
    val aiLoading: Boolean = false,
    val aiDiagnosis: PaperTuneDiagnosis? = null,
    val showPaywall: Boolean = false,
    val showAiSheet: Boolean = false,
    val showCompareDialog: Boolean = false,
    val editingBow: BowInput? = null,
) {
    val isPro: Boolean get() = billing.activeTier == AppTier.PRO

    companion object {
        fun defaultBows(): List<BowInput> = listOf(
            BowInput(
                id = "bow-compound-70",
                name = "Field Compound 70#",
                bowType = BowType.COMPOUND,
                drawWeightLbs = 70.0,
                drawLengthIn = 29.0,
                iboSpeedFps = 335.0,
                braceHeightIn = 6.5,
                letOffPct = 80,
                sightRadiusIn = 28.0,
                clicksPerInchAt20Yd = 20,
            ),
            BowInput(
                id = "bow-recurve-42",
                name = "Target Recurve 42#",
                bowType = BowType.RECURVE,
                drawWeightLbs = 42.0,
                drawLengthIn = 28.5,
                iboSpeedFps = 215.0,
                braceHeightIn = 8.5,
                letOffPct = 0,
                sightRadiusIn = 30.0,
                clicksPerInchAt20Yd = 24,
            ),
        )

        fun defaultArrows(): List<ArrowInput> = listOf(
            ArrowInput(
                id = "arrow-hunting-340",
                bowId = "bow-compound-70",
                name = "340 Hunting Carbon",
                shaftLengthIn = 28.5,
                shaftGpi = 8.9,
                shaftSpine = 340,
                pointGrains = 125.0,
                insertGrains = 50.0,
                vanesGrains = 24.0,
                nockWrapGrains = 18.0,
                useAutoBalance = true,
                manualBalanceFromNockIn = 17.6,
            ),
            ArrowInput(
                id = "arrow-indoor-500",
                bowId = "bow-recurve-42",
                name = "500 Target X-Line",
                shaftLengthIn = 29.0,
                shaftGpi = 6.8,
                shaftSpine = 500,
                pointGrains = 100.0,
                insertGrains = 15.0,
                vanesGrains = 18.0,
                nockWrapGrains = 14.0,
                useAutoBalance = true,
                manualBalanceFromNockIn = 16.5,
            ),
        )
    }
}

@Serializable
private data class LocalDraftState(
    val draftArrow: ArrowInput = WorkbenchUiState.defaultArrows().first(),
    val targetFace: TargetFaceType = TargetFaceType.WA_10_RING,
    val targetDistanceYards: Int = 20,
    val currentImpacts: List<ArrowImpact> = emptyList(),
    val aiLoading: Boolean = false,
    val aiDiagnosis: PaperTuneDiagnosis? = null,
    val showPaywall: Boolean = false,
    val showAiSheet: Boolean = false,
    val showCompareDialog: Boolean = false,
    val editingBow: BowInput? = null,
    val isSyncingCloud: Boolean = false,
    val cloudMessage: String? = null,
)

class NockTuneViewModel @JvmOverloads constructor(
    application: Application,
    private val savedStateHandle: SavedStateHandle = SavedStateHandle(),
    private val prefsRepo: PreferencesRepository = PreferencesRepository(application),
) : AndroidViewModel(application) {

    private val db = NockTuneDatabase.getInstance(application)
    private val dao = db.dao()
    private val billingManager = PlayBillingManager(application, prefsRepo, viewModelScope)
    private val paperTuneCoach = PaperTuneCoach(application)
    private val cloudSyncRepo = CloudSyncRepository(application)
    private val draftJson = Json { ignoreUnknownKeys = true }

    private val localDraft = MutableStateFlow(
        savedStateHandle.get<String>("nocktune_draft")?.let { raw ->
            runCatching { draftJson.decodeFromString<LocalDraftState>(raw) }.getOrNull()
        } ?: LocalDraftState(),
    )
    private val _messages = MutableSharedFlow<String>(extraBufferCapacity = 8)
    val messages: SharedFlow<String> = _messages.asSharedFlow()

    val uiState: StateFlow<WorkbenchUiState> = combine(
        dao.observeBows(),
        dao.observeArrows(),
        dao.observeSessions(),
        prefsRepo.preferencesFlow,
        billingManager.state,
        localDraft,
    ) { values ->
        @Suppress("UNCHECKED_CAST")
        val bowEntities = values[0] as List<BowSetupEntity>

        @Suppress("UNCHECKED_CAST")
        val arrowEntities = values[1] as List<ArrowBuildEntity>

        @Suppress("UNCHECKED_CAST")
        val sessionEntities = values[2] as List<TargetSessionEntity>
        val prefs = values[3] as AppPreferences
        val billing = values[4] as BillingUiState
        val draft = values[5] as LocalDraftState

        val bows = if (bowEntities.isEmpty()) WorkbenchUiState.defaultBows() else bowEntities.map { it.toDomain() }
        val arrows = if (arrowEntities.isEmpty()) WorkbenchUiState.defaultArrows() else arrowEntities.map { it.toDomain() }
        val activeBow = bows.firstOrNull { it.id == prefs.activeBowId } ?: bows.first()

        val telemetry = BallisticsEngine.computeArrowTelemetry(
            bow = activeBow,
            arrow = draft.draftArrow,
            coldPreset = prefs.coldPreset,
            coldDropEnabled = prefs.coldDropEnabled,
        )
        val anchor = SightAnchorConfig(
            mark20YdMm = prefs.mark20YdMm,
            mark60YdMm = prefs.mark60YdMm,
            unitIsMeters = prefs.unitIsMeters,
            coldPreset = prefs.coldPreset,
            coldDropEnabled = prefs.coldDropEnabled,
            housingCurveCompensation = true,
        )
        val ticks = BallisticsEngine.generateSightTape(anchor, telemetry, activeBow)
        val groupAnalysis = BallisticsEngine.analyzeGroup(
            impacts = draft.currentImpacts,
            distanceYards = draft.targetDistanceYards,
            clicksPerInchAt20Yd = activeBow.clicksPerInchAt20Yd,
        )
        val savedSessions = sessionEntities.map { it.toDomain(activeBow.clicksPerInchAt20Yd) }
        val cloudStatus = cloudSyncRepo.currentStatus().copy(
            isSyncing = draft.isSyncingCloud,
            lastMessage = draft.cloudMessage,
        )

        WorkbenchUiState(
            bows = bows,
            activeBow = activeBow,
            savedArrows = arrows,
            draftArrow = draft.draftArrow,
            telemetry = telemetry,
            sightAnchor = anchor,
            sightTicks = ticks,
            targetFace = draft.targetFace,
            targetDistanceYards = draft.targetDistanceYards,
            currentImpacts = draft.currentImpacts,
            groupAnalysis = groupAnalysis,
            savedSessions = savedSessions,
            preferences = prefs,
            billing = billing,
            cloudSync = cloudStatus,
            aiLoading = draft.aiLoading,
            aiDiagnosis = draft.aiDiagnosis,
            showPaywall = draft.showPaywall,
            showAiSheet = draft.showAiSheet,
            showCompareDialog = draft.showCompareDialog,
            editingBow = draft.editingBow,
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000L),
        initialValue = WorkbenchUiState(),
    )

    init {
        seedDefaultsIfEmpty()
        billingManager.startConnectionAndRefresh()
        viewModelScope.launch {
            localDraft.collect { draft ->
                savedStateHandle["nocktune_draft"] = draftJson.encodeToString(draft.copy(aiLoading = false))
            }
        }
    }

    private fun seedDefaultsIfEmpty() {
        viewModelScope.launch(Dispatchers.IO) {
            if (dao.observeBows().first().isEmpty()) {
                dao.upsertBows(WorkbenchUiState.defaultBows().map { BowSetupEntity.fromDomain(it) })
            }
            if (dao.observeArrows().first().isEmpty()) {
                dao.upsertArrows(WorkbenchUiState.defaultArrows().map { ArrowBuildEntity.fromDomain(it) })
            }
        }
    }

    fun onResume() {
        billingManager.onResumeReconcile()
    }

    fun updateDraftArrow(transform: (ArrowInput) -> ArrowInput) {
        localDraft.update { it.copy(draftArrow = transform(it.draftArrow)) }
    }

    fun loadArrowIntoWorkbench(arrow: ArrowInput) {
        localDraft.update { it.copy(draftArrow = arrow) }
        viewModelScope.launch {
            prefsRepo.setActiveRig(uiState.value.activeBow.id, arrow.id)
        }
    }

    fun selectActiveBow(bow: BowInput) {
        viewModelScope.launch {
            prefsRepo.setActiveRig(bow.id, uiState.value.draftArrow.id)
        }
    }

    fun saveDraftArrow() {
        val current = uiState.value
        val toSave = current.draftArrow.copy(
            id = if (current.draftArrow.id.isBlank()) "arrow-${System.currentTimeMillis()}" else current.draftArrow.id,
            bowId = current.activeBow.id,
        )
        viewModelScope.launch(Dispatchers.IO) {
            dao.upsertArrow(ArrowBuildEntity.fromDomain(toSave))
            prefsRepo.setActiveRig(current.activeBow.id, toSave.id)
            _messages.tryEmit(getApplication<Application>().getString(R.string.msg_arrow_saved))
        }
    }

    fun saveNewArrowCopy() {
        val current = uiState.value
        val copy = current.draftArrow.copy(
            id = "arrow-${System.currentTimeMillis()}",
            bowId = current.activeBow.id,
            name = "${current.draftArrow.name} (${current.draftArrow.pointGrains.toInt()}gr)",
        )
        localDraft.update { it.copy(draftArrow = copy) }
        viewModelScope.launch(Dispatchers.IO) {
            dao.upsertArrow(ArrowBuildEntity.fromDomain(copy))
            prefsRepo.setActiveRig(current.activeBow.id, copy.id)
            _messages.tryEmit(getApplication<Application>().getString(R.string.msg_arrow_saved))
        }
    }

    fun deleteArrow(id: String) {
        viewModelScope.launch(Dispatchers.IO) {
            dao.deleteArrowById(id)
        }
    }

    fun setTargetFace(face: TargetFaceType) {
        localDraft.update { it.copy(targetFace = face) }
    }

    fun setTargetDistance(yards: Int) {
        localDraft.update { it.copy(targetDistanceYards = yards.coerceIn(10, 100)) }
    }

    fun plotShot(xInches: Double, yInches: Double) {
        val face = localDraft.value.targetFace
        val (score, isX) = BallisticsEngine.scoreShot(xInches, yInches, face)
        val shot = ArrowImpact(
            id = "shot-${System.currentTimeMillis()}-${localDraft.value.currentImpacts.size}",
            xInches = xInches,
            yInches = yInches,
            ringScore = score,
            isX = isX,
        )
        localDraft.update { it.copy(currentImpacts = it.currentImpacts + shot) }
    }

    fun undoLastShot() {
        localDraft.update {
            if (it.currentImpacts.isEmpty()) it else it.copy(currentImpacts = it.currentImpacts.dropLast(1))
        }
    }

    fun clearShots() {
        localDraft.update { it.copy(currentImpacts = emptyList()) }
    }

    fun saveTargetSession() {
        val state = uiState.value
        if (state.currentImpacts.isEmpty()) return
        val session = SavedTargetSession(
            id = "session-${System.currentTimeMillis()}",
            bowId = state.activeBow.id,
            distanceYards = state.targetDistanceYards,
            faceType = state.targetFace,
            impacts = state.currentImpacts,
            analysis = state.groupAnalysis,
            createdAtEpochMs = System.currentTimeMillis(),
        )
        viewModelScope.launch(Dispatchers.IO) {
            dao.upsertSession(TargetSessionEntity.fromDomain(session))
            _messages.tryEmit(getApplication<Application>().getString(R.string.msg_session_saved))
        }
    }

    fun deleteSession(id: String) {
        viewModelScope.launch(Dispatchers.IO) {
            dao.deleteSessionById(id)
        }
    }

    fun updateSightCalibration(
        mark20YdMm: Double = uiState.value.sightAnchor.mark20YdMm,
        mark60YdMm: Double = uiState.value.sightAnchor.mark60YdMm,
        unitIsMeters: Boolean = uiState.value.sightAnchor.unitIsMeters,
        coldPreset: ColdWeatherPreset = uiState.value.sightAnchor.coldPreset,
        coldDropEnabled: Boolean = uiState.value.sightAnchor.coldDropEnabled,
    ) {
        if (coldDropEnabled && !uiState.value.isPro) {
            openPaywall()
            return
        }
        viewModelScope.launch {
            prefsRepo.setSightCalibration(
                mark20YdMm = mark20YdMm.coerceIn(0.0, 50.0),
                mark60YdMm = mark60YdMm.coerceIn((mark20YdMm + 10.0), 120.0),
                unitIsMeters = unitIsMeters,
                coldPreset = coldPreset,
                coldDropEnabled = coldDropEnabled,
            )
        }
    }

    fun printSightTapePdf(context: Context) {
        val state = uiState.value
        if (!state.isPro) {
            openPaywall()
            return
        }
        val unitLabel = if (state.sightAnchor.unitIsMeters) {
            context.getString(R.string.unit_m)
        } else {
            context.getString(R.string.unit_yd)
        }
        SightTapePrintLauncher.launchPrintJob(
            context = context,
            bow = state.activeBow,
            arrow = state.draftArrow,
            telemetry = state.telemetry,
            unitLabel = unitLabel,
            ticks = state.sightTicks,
        )
    }

    fun toggleOutdoorHighContrast(enabled: Boolean) {
        viewModelScope.launch { prefsRepo.setOutdoorHighContrast(enabled) }
    }

    fun toggleDynamicColor(enabled: Boolean) {
        viewModelScope.launch { prefsRepo.setDynamicColorEnabled(enabled) }
    }

    fun openCompareBuilds() {
        val state = uiState.value
        if (state.savedArrows.size > 2 && !state.isPro) {
            _messages.tryEmit(getApplication<Application>().getString(R.string.msg_pro_required_compare))
            openPaywall()
            return
        }
        localDraft.update { it.copy(showCompareDialog = true) }
    }

    fun closeCompareBuilds() {
        localDraft.update { it.copy(showCompareDialog = false) }
    }

    fun openBowEditor(bow: BowInput?) {
        localDraft.update { it.copy(editingBow = bow) }
    }

    fun saveBow(bow: BowInput) {
        viewModelScope.launch(Dispatchers.IO) {
            dao.upsertBow(BowSetupEntity.fromDomain(bow))
            prefsRepo.setActiveRig(bow.id, uiState.value.draftArrow.id)
            localDraft.update { it.copy(editingBow = null) }
            _messages.tryEmit(getApplication<Application>().getString(R.string.msg_bow_saved))
        }
    }

    fun openPaywall() {
        localDraft.update { it.copy(showPaywall = true) }
    }

    fun closePaywall() {
        localDraft.update { it.copy(showPaywall = false) }
    }

    fun purchasePlan(activity: Activity, plan: ProPlan) {
        billingManager.launchPurchase(activity, plan)
    }

    fun restorePurchases() {
        billingManager.restorePurchases()
    }

    fun setProPreviewEnabled(enabled: Boolean) {
        billingManager.setProPreviewEnabled(enabled)
    }

    fun openAiCoach() {
        localDraft.update { it.copy(showAiSheet = true) }
    }

    fun closeAiCoach() {
        localDraft.update { it.copy(showAiSheet = false) }
    }

    fun runAiPaperTune(imageUri: Uri?, preset: TearPatternPreset) {
        val state = uiState.value
        localDraft.update { it.copy(aiLoading = true) }
        viewModelScope.launch {
            val diagnosis = paperTuneCoach.analyzePaperTune(
                imageUri = imageUri,
                selectedPattern = preset,
                bow = state.activeBow,
                telemetry = state.telemetry,
                groupAnalysis = state.groupAnalysis,
            )
            withContext(Dispatchers.IO) {
                dao.upsertPaperTuneLog(
                    PaperTuneLogEntity(
                        id = "tune-${System.currentTimeMillis()}",
                        bowId = state.activeBow.id,
                        tearDirection = diagnosis.tearDirection,
                        restAdjustment = diagnosis.restAdjustment,
                        camGuidance = diagnosis.camOrBraceGuidance,
                        broadheadBiasSummary = diagnosis.broadheadBiasSummary,
                        isOfflineFallback = diagnosis.isOfflineFallback,
                        createdAtEpochMs = System.currentTimeMillis(),
                    ),
                )
            }
            cloudSyncRepo.logAiHistory(diagnosis)
            localDraft.update { it.copy(aiLoading = false, aiDiagnosis = diagnosis) }
        }
    }

    fun signInWithGoogle(activityContext: Context) {
        viewModelScope.launch {
            localDraft.update { it.copy(isSyncingCloud = true) }
            val result = cloudSyncRepo.signInWithGoogle(activityContext)
            localDraft.update {
                it.copy(
                    isSyncingCloud = false,
                    cloudMessage = result.fold(
                        onSuccess = { status -> status.lastMessage },
                        onFailure = { err -> err.localizedMessage },
                    ),
                )
            }
        }
    }

    fun signOut() {
        cloudSyncRepo.signOut()
        localDraft.update { it.copy(cloudMessage = null) }
    }

    fun syncCloudBackup() {
        val state = uiState.value
        if (!state.isPro) {
            openPaywall()
            return
        }
        viewModelScope.launch {
            localDraft.update { it.copy(isSyncingCloud = true) }
            val result = cloudSyncRepo.syncRecordsToCloud(
                bows = state.bows.map { BowSetupEntity.fromDomain(it) },
                arrows = state.savedArrows.map { ArrowBuildEntity.fromDomain(it) },
                sessions = state.savedSessions.map { TargetSessionEntity.fromDomain(it) },
                prefs = state.preferences,
            )
            localDraft.update {
                it.copy(
                    isSyncingCloud = false,
                    cloudMessage = result.fold(
                        onSuccess = { msg -> msg },
                        onFailure = { err -> err.localizedMessage },
                    ),
                )
            }
        }
    }

    fun buildArrowCsv(): String {
        val state = uiState.value
        val rows = state.savedArrows.map { a ->
            a to BallisticsEngine.computeArrowTelemetry(state.activeBow, a)
        }
        return CsvSanitizer.formatArrowRecipesCsv(state.activeBow, rows)
    }

    fun buildSightTapeCsv(): String {
        val state = uiState.value
        val unitLabel = if (state.sightAnchor.unitIsMeters) "m" else "yd"
        return CsvSanitizer.formatSightTapeCsv(
            bowName = state.activeBow.name,
            arrowName = state.draftArrow.name,
            unitLabel = unitLabel,
            ticks = state.sightTicks,
        )
    }

    fun buildBackupJson(): String {
        val state = uiState.value
        return CsvSanitizer.encodeBackupJson(
            NockTuneBackupPayload(
                exportedAtEpochMs = System.currentTimeMillis(),
                bows = state.bows,
                arrows = state.savedArrows,
                sessions = state.savedSessions,
            ),
        )
    }

    fun importBackupJson(uri: Uri) {
        val app = getApplication<Application>()
        viewModelScope.launch(Dispatchers.IO) {
            val outcome = runCatching {
                val stream = checkNotNull(app.contentResolver.openInputStream(uri)) {
                    "Cannot read selected file"
                }
                val bytes = stream.use { it.readBytes() }
                val payload = CsvSanitizer.decodeBackupJson(bytes).getOrThrow()
                dao.upsertBows(payload.bows.map { BowSetupEntity.fromDomain(it) })
                dao.upsertArrows(payload.arrows.map { ArrowBuildEntity.fromDomain(it) })
                dao.upsertSessions(payload.sessions.map { TargetSessionEntity.fromDomain(it) })
                payload
            }
            outcome.fold(
                onSuccess = { payload ->
                    _messages.tryEmit(
                        app.getString(R.string.msg_import_ok, payload.bows.size, payload.arrows.size),
                    )
                },
                onFailure = { err ->
                    _messages.tryEmit(
                        app.getString(R.string.msg_import_failed, err.localizedMessage ?: "Invalid JSON"),
                    )
                },
            )
        }
    }

    override fun onCleared() {
        billingManager.destroy()
        super.onCleared()
    }
}
