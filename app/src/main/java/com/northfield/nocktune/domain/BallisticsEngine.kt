package com.northfield.nocktune.domain

import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.hypot
import kotlin.math.pow
import kotlin.math.roundToInt
import kotlin.math.sqrt

object BallisticsEngine {

    private const val KE_DIVISOR = 450240.0
    private const val MOMENTUM_DIVISOR = 225218.0
    private const val MIN_SHAFT_LENGTH_IN = 20.0
    private const val MAX_SHAFT_LENGTH_IN = 35.0
    private const val TARGET_FACE_RADIUS_IN = 7.8

    fun computeArrowTelemetry(
        bow: BowInput,
        arrow: ArrowInput,
        coldPreset: ColdWeatherPreset = ColdWeatherPreset.STANDARD_70F,
        coldDropEnabled: Boolean = false,
    ): ArrowTelemetry {
        val length = arrow.shaftLengthIn.coerceIn(MIN_SHAFT_LENGTH_IN, MAX_SHAFT_LENGTH_IN)
        val shaftMass = (length * arrow.shaftGpi).coerceAtLeast(1.0)
        val pointMass = arrow.pointGrains.coerceAtLeast(0.0)
        val insertMass = arrow.insertGrains.coerceAtLeast(0.0)
        val vanesMass = arrow.vanesGrains.coerceAtLeast(0.0)
        val nockWrapMass = arrow.nockWrapGrains.coerceAtLeast(0.0)

        val totalGrains = shaftMass + pointMass + insertMass + vanesMass + nockWrapMass
        val safeTotal = totalGrains.coerceAtLeast(1.0)
        val drawWeight = bow.drawWeightLbs.coerceIn(15.0, 100.0)
        val grainsPerPound = safeTotal / drawWeight

        val midpoint = length / 2.0
        val computedBalance = (
            (nockWrapMass * 0.45) +
                (vanesMass * 2.25) +
                (shaftMass * midpoint) +
                (insertMass * (length - 0.5)) +
                (pointMass * (length + 0.45))
            ) / safeTotal

        val balancePoint = if (arrow.useAutoBalance) {
            computedBalance
        } else {
            arrow.manualBalanceFromNockIn.coerceIn(1.0, length + 1.0)
        }

        // Exact spec formula: %FOC = 100 * ((BalancePoint - L/2) / L)
        val focPercent = 100.0 * ((balancePoint - midpoint) / length)
        val focZone = when {
            focPercent < 8.0 -> FocZone.UNDER
            focPercent < 12.0 -> FocZone.TARGET
            focPercent <= 18.0 -> FocZone.HUNTING
            else -> FocZone.EXTREME
        }

        val bowBaseSpeed = when (bow.bowType) {
            BowType.COMPOUND -> bow.iboSpeedFps
            BowType.RECURVE -> (bow.iboSpeedFps * 0.62).coerceIn(150.0, 235.0)
            BowType.LONGBOW -> (bow.iboSpeedFps * 0.56).coerceIn(135.0, 210.0)
        }
        val iboDrawLengthDelta = (bow.drawLengthIn - 30.0) * 10.0
        val bracePenalty = if (bow.bowType == BowType.COMPOUND) {
            (7.0 - bow.braceHeightIn) * 4.0
        } else {
            0.0
        }
        val iboRefWeight = drawWeight * 5.0
        val weightPenalty = (safeTotal - iboRefWeight) / 2.85
        val rawSpeed = (bowBaseSpeed + iboDrawLengthDelta + bracePenalty - weightPenalty)
            .coerceIn(115.0, 385.0)

        val tempFactor = if (coldDropEnabled && coldPreset.tempFahrenheit < 60) {
            1.0 - ((60 - coldPreset.tempFahrenheit) * 0.0028)
        } else {
            1.0
        }
        val estSpeedFps = rawSpeed * tempFactor

        // Exact spec formula: KE = mv^2 / 450240
        val kineticEnergyFtLb = (safeTotal * estSpeedFps * estSpeedFps) / KE_DIVISOR
        val momentumSlugFtS = (safeTotal * estSpeedFps) / MOMENTUM_DIVISOR

        val effectiveWeight = drawWeight +
            ((bow.drawLengthIn - 28.0) * 2.5) +
            (((pointMass + insertMass) - 100.0) * 0.14) +
            when (bow.bowType) {
                BowType.COMPOUND -> ((bow.iboSpeedFps - 315.0).coerceAtLeast(0.0) * 0.22)
                BowType.RECURVE -> -10.0
                BowType.LONGBOW -> -16.0
            }
        val recommendedSpine = (
            1800.0 - (effectiveWeight * 21.0) - ((30.0 - length) * 14.0)
            ).coerceIn(220.0, 700.0).roundToInt()

        val actualSpine = arrow.shaftSpine.coerceIn(150, 900).toDouble()
        val spineDeltaPct = ((actualSpine - recommendedSpine) / recommendedSpine.toDouble()) * 100.0
        val spineMatchStatus = when {
            spineDeltaPct < -8.0 -> SpineMatchStatus.STIFF
            spineDeltaPct > 8.0 -> SpineMatchStatus.WEAK
            else -> SpineMatchStatus.OPTIMAL
        }

        return ArrowTelemetry(
            totalGrains = totalGrains,
            grainsPerPound = grainsPerPound,
            balancePointFromNockIn = balancePoint,
            midpointFromNockIn = midpoint,
            focPercent = focPercent,
            focZone = focZone,
            estSpeedFps = estSpeedFps,
            kineticEnergyFtLb = kineticEnergyFtLb,
            momentumSlugFtS = momentumSlugFtS,
            recommendedSpine = recommendedSpine,
            spineMatchStatus = spineMatchStatus,
            spineDeltaPct = spineDeltaPct,
        )
    }

    fun generateSightTape(
        anchor: SightAnchorConfig,
        telemetry: ArrowTelemetry,
        bow: BowInput,
    ): List<SightTickMark> {
        val anchorStart = if (anchor.unitIsMeters) 18 else 20
        val anchorMid = if (anchor.unitIsMeters) 55 else 60
        val maxDistance = if (anchor.unitIsMeters) 90 else 100

        val totalSpanMm = (anchor.mark60YdMm - anchor.mark20YdMm).coerceAtLeast(8.0)
        val deltaSpan = (anchorMid - anchorStart).toDouble()

        val speedNorm = (290.0 / telemetry.estSpeedFps.coerceIn(130.0, 380.0)).pow(1.6)
        val curvatureFactor = if (anchor.housingCurveCompensation) {
            (0.0115 * speedNorm * (bow.sightRadiusIn / 28.0)).coerceIn(0.004, 0.025)
        } else {
            0.0075
        }
        val quadCoeff = (totalSpanMm * curvatureFactor / deltaSpan).coerceIn(0.002, 0.035)
        val linearCoeff = ((totalSpanMm - (quadCoeff * deltaSpan * deltaSpan)) / deltaSpan)
            .coerceAtLeast(0.15)

        val ticks = ArrayList<SightTickMark>(maxDistance - anchorStart + 1)
        var prevDrop = 0.0
        for (dist in anchorStart..maxDistance) {
            val dx = (dist - anchorStart).toDouble()
            val drop = (quadCoeff * dx * dx) + (linearCoeff * dx)
            val gap = if (dist == anchorStart) 0.0 else (drop - prevDrop).coerceAtLeast(0.0)
            ticks.add(
                SightTickMark(
                    distance = dist,
                    dropFromAnchorMm = drop,
                    gapFromPrevMm = gap,
                ),
            )
            prevDrop = drop
        }
        return ticks
    }

    fun scoreShot(
        xInches: Double,
        yInches: Double,
        faceType: TargetFaceType,
    ): Pair<Int, Boolean> {
        return when (faceType) {
            TargetFaceType.WA_10_RING -> {
                val r = hypot(xInches, yInches)
                val ringWidth = 0.78
                val ring = (10 - (r / ringWidth).toInt()).coerceIn(0, 10)
                val isX = r <= (ringWidth * 0.5)
                val score = if (r > TARGET_FACE_RADIUS_IN) 0 else ring
                score to isX
            }
            TargetFaceType.NFAA_5_SPOT -> {
                val centers = listOf(
                    0.0 to 0.0,
                    -3.6 to -3.6,
                    3.6 to -3.6,
                    -3.6 to 3.6,
                    3.6 to 3.6,
                )
                val minDist = centers.minOf { (cx, cy) -> hypot(xInches - cx, yInches - cy) }
                val score = when {
                    minDist <= 0.65 -> 5
                    minDist <= 1.30 -> 4
                    minDist <= 1.95 -> 3
                    minDist <= 2.60 -> 2
                    minDist <= 3.25 -> 1
                    else -> 0
                }
                val isX = minDist <= 0.35
                score to isX
            }
            TargetFaceType.VEGAS_3_RING -> {
                val centers = listOf(
                    0.0 to -2.8,
                    -2.9 to 2.2,
                    2.9 to 2.2,
                )
                val minDist = centers.minOf { (cx, cy) -> hypot(xInches - cx, yInches - cy) }
                val score = when {
                    minDist <= 0.78 -> 10
                    minDist <= 1.56 -> 9
                    minDist <= 2.34 -> 8
                    minDist <= 3.12 -> 7
                    minDist <= 3.90 -> 6
                    else -> 0
                }
                val isX = minDist <= 0.39
                score to isX
            }
        }
    }

    fun analyzeGroup(
        impacts: List<ArrowImpact>,
        distanceYards: Int,
        clicksPerInchAt20Yd: Int,
    ): GroupAnalysis {
        if (impacts.isEmpty()) {
            return GroupAnalysis(
                shotCount = 0,
                totalScore = 0,
                xCount = 0,
                meanXIn = 0.0,
                meanYIn = 0.0,
                meanRadiusIn = 0.0,
                cep50RadiusIn = 0.0,
                extremeSpreadIn = 0.0,
                windageMovesRight = true,
                windageClicks = 0,
                elevationMovesUp = true,
                elevationClicks = 0,
            )
        }

        val n = impacts.size.toDouble()
        val meanX = impacts.sumOf { it.xInches } / n
        val meanY = impacts.sumOf { it.yInches } / n
        val radii = impacts.map { hypot(it.xInches - meanX, it.yInches - meanY) }.sorted()
        val meanRadius = radii.sum() / n
        val cep50 = if (impacts.size >= 3) {
            radii[radii.size / 2]
        } else {
            val rms = sqrt(radii.sumOf { it * it } / n)
            rms * (1.1774 / sqrt(PI))
        }

        var maxSpread = 0.0
        for (i in impacts.indices) {
            for (j in i + 1 until impacts.size) {
                val d = hypot(
                    impacts[i].xInches - impacts[j].xInches,
                    impacts[i].yInches - impacts[j].yInches,
                )
                if (d > maxSpread) maxSpread = d
            }
        }

        val scaleFactor = 20.0 / distanceYards.coerceIn(5, 100).toDouble()
        val clicksPerInchAtDistance = clicksPerInchAt20Yd.coerceIn(4, 60) * scaleFactor
        val windageClicks = (abs(meanX) * clicksPerInchAtDistance).roundToInt()
        val elevationClicks = (abs(meanY) * clicksPerInchAtDistance).roundToInt()

        // Chase the arrow: positive X (hit right) -> move sight right; negative Y (hit high on canvas) -> move sight up.
        return GroupAnalysis(
            shotCount = impacts.size,
            totalScore = impacts.sumOf { it.ringScore },
            xCount = impacts.count { it.isX },
            meanXIn = meanX,
            meanYIn = meanY,
            meanRadiusIn = meanRadius,
            cep50RadiusIn = cep50,
            extremeSpreadIn = maxSpread,
            windageMovesRight = meanX >= 0.0,
            windageClicks = windageClicks,
            elevationMovesUp = meanY <= 0.0,
            elevationClicks = elevationClicks,
        )
    }
}
