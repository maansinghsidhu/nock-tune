package com.northfield.nocktune.domain

import kotlinx.serialization.Serializable

@Serializable
enum class BowType {
    COMPOUND,
    RECURVE,
    LONGBOW,
}

@Serializable
enum class FocZone {
    UNDER,
    TARGET,
    HUNTING,
    EXTREME,
}

@Serializable
enum class SpineMatchStatus {
    STIFF,
    OPTIMAL,
    WEAK,
}

@Serializable
enum class TargetFaceType {
    WA_10_RING,
    NFAA_5_SPOT,
    VEGAS_3_RING,
}

@Serializable
enum class ColdWeatherPreset(val tempFahrenheit: Int) {
    STANDARD_70F(70),
    CHILLY_40F(40),
    FREEZING_15F(15),
}

@Serializable
data class BowInput(
    val id: String = "bow-default",
    val name: String = "Field Compound 70#",
    val bowType: BowType = BowType.COMPOUND,
    val drawWeightLbs: Double = 70.0,
    val drawLengthIn: Double = 29.0,
    val iboSpeedFps: Double = 335.0,
    val braceHeightIn: Double = 6.5,
    val letOffPct: Int = 80,
    val sightRadiusIn: Double = 28.0,
    val clicksPerInchAt20Yd: Int = 20,
)

@Serializable
data class ArrowInput(
    val id: String = "arrow-default",
    val bowId: String = "bow-default",
    val name: String = "340 Hunting Carbon",
    val shaftLengthIn: Double = 28.5,
    val shaftGpi: Double = 8.9,
    val shaftSpine: Int = 340,
    val pointGrains: Double = 125.0,
    val insertGrains: Double = 50.0,
    val vanesGrains: Double = 24.0,
    val nockWrapGrains: Double = 18.0,
    val useAutoBalance: Boolean = true,
    val manualBalanceFromNockIn: Double = 17.6,
)

@Serializable
data class ArrowTelemetry(
    val totalGrains: Double,
    val grainsPerPound: Double,
    val balancePointFromNockIn: Double,
    val midpointFromNockIn: Double,
    val focPercent: Double,
    val focZone: FocZone,
    val estSpeedFps: Double,
    val kineticEnergyFtLb: Double,
    val momentumSlugFtS: Double,
    val recommendedSpine: Int,
    val spineMatchStatus: SpineMatchStatus,
    val spineDeltaPct: Double,
)

@Serializable
data class SightAnchorConfig(
    val mark20YdMm: Double = 12.0,
    val mark60YdMm: Double = 56.0,
    val unitIsMeters: Boolean = false,
    val coldPreset: ColdWeatherPreset = ColdWeatherPreset.STANDARD_70F,
    val coldDropEnabled: Boolean = false,
    val housingCurveCompensation: Boolean = true,
)

@Serializable
data class SightTickMark(
    val distance: Int,
    val dropFromAnchorMm: Double,
    val gapFromPrevMm: Double,
)

@Serializable
data class ArrowImpact(
    val id: String,
    val xInches: Double,
    val yInches: Double,
    val ringScore: Int,
    val isX: Boolean,
    val endNumber: Int = 1,
)

@Serializable
data class GroupAnalysis(
    val shotCount: Int,
    val totalScore: Int,
    val xCount: Int,
    val meanXIn: Double,
    val meanYIn: Double,
    val meanRadiusIn: Double,
    val cep50RadiusIn: Double,
    val extremeSpreadIn: Double,
    val windageMovesRight: Boolean,
    val windageClicks: Int,
    val elevationMovesUp: Boolean,
    val elevationClicks: Int,
)

@Serializable
data class SavedTargetSession(
    val id: String,
    val bowId: String,
    val distanceYards: Int,
    val faceType: TargetFaceType,
    val impacts: List<ArrowImpact>,
    val analysis: GroupAnalysis,
    val createdAtEpochMs: Long,
)
