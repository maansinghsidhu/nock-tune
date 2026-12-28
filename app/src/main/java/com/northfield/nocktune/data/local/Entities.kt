package com.northfield.nocktune.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey
import com.northfield.nocktune.domain.ArrowImpact
import com.northfield.nocktune.domain.ArrowInput
import com.northfield.nocktune.domain.BallisticsEngine
import com.northfield.nocktune.domain.BowInput
import com.northfield.nocktune.domain.BowType
import com.northfield.nocktune.domain.SavedTargetSession
import com.northfield.nocktune.domain.TargetFaceType
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json

@Entity(tableName = "bow_setups")
data class BowSetupEntity(
    @PrimaryKey val id: String,
    val name: String,
    val bowType: String,
    val drawWeightLbs: Double,
    val drawLengthIn: Double,
    val iboSpeedFps: Double,
    val braceHeightIn: Double,
    val letOffPct: Int,
    val sightRadiusIn: Double,
    val clicksPerInchAt20Yd: Int,
    val updatedAtEpochMs: Long,
) {
    fun toDomain(): BowInput = BowInput(
        id = id,
        name = name,
        bowType = runCatching { BowType.valueOf(bowType) }.getOrDefault(BowType.COMPOUND),
        drawWeightLbs = drawWeightLbs,
        drawLengthIn = drawLengthIn,
        iboSpeedFps = iboSpeedFps,
        braceHeightIn = braceHeightIn,
        letOffPct = letOffPct,
        sightRadiusIn = sightRadiusIn,
        clicksPerInchAt20Yd = clicksPerInchAt20Yd,
    )

    companion object {
        fun fromDomain(
            bow: BowInput,
            updatedAtEpochMs: Long = System.currentTimeMillis(),
        ): BowSetupEntity = BowSetupEntity(
            id = bow.id,
            name = bow.name,
            bowType = bow.bowType.name,
            drawWeightLbs = bow.drawWeightLbs,
            drawLengthIn = bow.drawLengthIn,
            iboSpeedFps = bow.iboSpeedFps,
            braceHeightIn = bow.braceHeightIn,
            letOffPct = bow.letOffPct,
            sightRadiusIn = bow.sightRadiusIn,
            clicksPerInchAt20Yd = bow.clicksPerInchAt20Yd,
            updatedAtEpochMs = updatedAtEpochMs,
        )
    }
}

@Entity(tableName = "arrow_builds")
data class ArrowBuildEntity(
    @PrimaryKey val id: String,
    val bowId: String,
    val name: String,
    val shaftLengthIn: Double,
    val shaftGpi: Double,
    val shaftSpine: Int,
    val pointGrains: Double,
    val insertGrains: Double,
    val vanesGrains: Double,
    val nockWrapGrains: Double,
    val useAutoBalance: Boolean,
    val manualBalanceFromNockIn: Double,
    val updatedAtEpochMs: Long,
) {
    fun toDomain(): ArrowInput = ArrowInput(
        id = id,
        bowId = bowId,
        name = name,
        shaftLengthIn = shaftLengthIn,
        shaftGpi = shaftGpi,
        shaftSpine = shaftSpine,
        pointGrains = pointGrains,
        insertGrains = insertGrains,
        vanesGrains = vanesGrains,
        nockWrapGrains = nockWrapGrains,
        useAutoBalance = useAutoBalance,
        manualBalanceFromNockIn = manualBalanceFromNockIn,
    )

    companion object {
        fun fromDomain(
            arrow: ArrowInput,
            updatedAtEpochMs: Long = System.currentTimeMillis(),
        ): ArrowBuildEntity = ArrowBuildEntity(
            id = arrow.id,
            bowId = arrow.bowId,
            name = arrow.name,
            shaftLengthIn = arrow.shaftLengthIn,
            shaftGpi = arrow.shaftGpi,
            shaftSpine = arrow.shaftSpine,
            pointGrains = arrow.pointGrains,
            insertGrains = arrow.insertGrains,
            vanesGrains = arrow.vanesGrains,
            nockWrapGrains = arrow.nockWrapGrains,
            useAutoBalance = arrow.useAutoBalance,
            manualBalanceFromNockIn = arrow.manualBalanceFromNockIn,
            updatedAtEpochMs = updatedAtEpochMs,
        )
    }
}

@Entity(tableName = "target_sessions")
data class TargetSessionEntity(
    @PrimaryKey val id: String,
    val bowId: String,
    val distanceYards: Int,
    val faceType: String,
    val impactsJson: String,
    val shotCount: Int,
    val totalScore: Int,
    val meanRadiusIn: Double,
    val extremeSpreadIn: Double,
    val createdAtEpochMs: Long,
) {
    fun toDomain(clicksPerInchAt20Yd: Int = 20): SavedTargetSession {
        val impacts = runCatching {
            Json.decodeFromString<List<ArrowImpact>>(impactsJson)
        }.getOrDefault(emptyList())
        val face = runCatching { TargetFaceType.valueOf(faceType) }
            .getOrDefault(TargetFaceType.WA_10_RING)
        return SavedTargetSession(
            id = id,
            bowId = bowId,
            distanceYards = distanceYards,
            faceType = face,
            impacts = impacts,
            analysis = BallisticsEngine.analyzeGroup(impacts, distanceYards, clicksPerInchAt20Yd),
            createdAtEpochMs = createdAtEpochMs,
        )
    }

    companion object {
        fun fromDomain(session: SavedTargetSession): TargetSessionEntity = TargetSessionEntity(
            id = session.id,
            bowId = session.bowId,
            distanceYards = session.distanceYards,
            faceType = session.faceType.name,
            impactsJson = Json.encodeToString(session.impacts),
            shotCount = session.analysis.shotCount,
            totalScore = session.analysis.totalScore,
            meanRadiusIn = session.analysis.meanRadiusIn,
            extremeSpreadIn = session.analysis.extremeSpreadIn,
            createdAtEpochMs = session.createdAtEpochMs,
        )
    }
}

@Entity(tableName = "paper_tune_logs")
data class PaperTuneLogEntity(
    @PrimaryKey val id: String,
    val bowId: String,
    val tearDirection: String,
    val restAdjustment: String,
    val camGuidance: String,
    val broadheadBiasSummary: String,
    val isOfflineFallback: Boolean,
    val createdAtEpochMs: Long,
)
