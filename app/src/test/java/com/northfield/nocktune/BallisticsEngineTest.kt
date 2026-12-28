package com.northfield.nocktune

import com.google.common.truth.Truth.assertThat
import com.northfield.nocktune.domain.ArrowImpact
import com.northfield.nocktune.domain.ArrowInput
import com.northfield.nocktune.domain.BallisticsEngine
import com.northfield.nocktune.domain.BowInput
import com.northfield.nocktune.domain.ColdWeatherPreset
import com.northfield.nocktune.domain.FocZone
import com.northfield.nocktune.domain.SightAnchorConfig
import com.northfield.nocktune.domain.SpineMatchStatus
import com.northfield.nocktune.domain.TargetFaceType
import org.junit.Test
import kotlin.math.abs

class BallisticsEngineTest {

    private val defaultBow = BowInput(
        drawWeightLbs = 70.0,
        drawLengthIn = 29.0,
        iboSpeedFps = 335.0,
        braceHeightIn = 6.5,
        clicksPerInchAt20Yd = 20,
    )

    private val defaultArrow = ArrowInput(
        shaftLengthIn = 28.5,
        shaftGpi = 8.9,
        shaftSpine = 340,
        pointGrains = 125.0,
        insertGrains = 50.0,
        vanesGrains = 24.0,
        nockWrapGrains = 18.0,
        useAutoBalance = true,
    )

    @Test
    fun `manual balance point computes exact FOC formula`() {
        val arrow = defaultArrow.copy(
            shaftLengthIn = 30.0,
            useAutoBalance = false,
            manualBalanceFromNockIn = 18.0,
        )
        // %FOC = 100 * ((18 - 15) / 30) = 10.0%
        val telemetry = BallisticsEngine.computeArrowTelemetry(defaultBow, arrow)
        assertThat(telemetry.focPercent).isWithin(0.001).of(10.0)
        assertThat(telemetry.focZone).isEqualTo(FocZone.TARGET)
    }

    @Test
    fun `adding point weight increases total grains and FOC`() {
        val light = BallisticsEngine.computeArrowTelemetry(
            defaultBow,
            defaultArrow.copy(pointGrains = 100.0),
        )
        val heavy = BallisticsEngine.computeArrowTelemetry(
            defaultBow,
            defaultArrow.copy(pointGrains = 200.0),
        )
        assertThat(heavy.totalGrains).isGreaterThan(light.totalGrains)
        assertThat(heavy.focPercent).isGreaterThan(light.focPercent)
        assertThat(heavy.estSpeedFps).isLessThan(light.estSpeedFps)
    }

    @Test
    fun `kinetic energy matches mv2 over 450240 formula`() {
        val t = BallisticsEngine.computeArrowTelemetry(defaultBow, defaultArrow)
        val expectedKe = (t.totalGrains * t.estSpeedFps * t.estSpeedFps) / 450240.0
        assertThat(t.kineticEnergyFtLb).isWithin(0.01).of(expectedKe)
    }

    @Test
    fun `spine status classifies stiff optimal and weak correctly`() {
        val stiff = BallisticsEngine.computeArrowTelemetry(defaultBow, defaultArrow.copy(shaftSpine = 200))
        val weak = BallisticsEngine.computeArrowTelemetry(defaultBow, defaultArrow.copy(shaftSpine = 600))
        assertThat(stiff.spineMatchStatus).isEqualTo(SpineMatchStatus.STIFF)
        assertThat(weak.spineMatchStatus).isEqualTo(SpineMatchStatus.WEAK)
    }

    @Test
    fun `sight tape interpolation hits 20yd and 60yd anchors monotonically`() {
        val telemetry = BallisticsEngine.computeArrowTelemetry(defaultBow, defaultArrow)
        val anchor = SightAnchorConfig(mark20YdMm = 10.0, mark60YdMm = 58.0)
        val ticks = BallisticsEngine.generateSightTape(anchor, telemetry, defaultBow)

        assertThat(ticks.first().distance).isEqualTo(20)
        assertThat(ticks.first().dropFromAnchorMm).isWithin(0.001).of(0.0)
        val tick60 = ticks.first { it.distance == 60 }
        assertThat(tick60.dropFromAnchorMm).isWithin(0.05).of(48.0)
        assertThat(ticks.last().distance).isEqualTo(100)
        for (i in 1 until ticks.size) {
            assertThat(ticks[i].dropFromAnchorMm).isGreaterThan(ticks[i - 1].dropFromAnchorMm)
        }
    }

    @Test
    fun `cold weather preset lowers estimated speed`() {
        val warm = BallisticsEngine.computeArrowTelemetry(
            defaultBow,
            defaultArrow,
            coldPreset = ColdWeatherPreset.STANDARD_70F,
            coldDropEnabled = true,
        )
        val freezing = BallisticsEngine.computeArrowTelemetry(
            defaultBow,
            defaultArrow,
            coldPreset = ColdWeatherPreset.FREEZING_15F,
            coldDropEnabled = true,
        )
        assertThat(freezing.estSpeedFps).isLessThan(warm.estSpeedFps)
    }

    @Test
    fun `target scoring and group dispersion compute sight clicks`() {
        val (s1, x1) = BallisticsEngine.scoreShot(0.1, -0.1, TargetFaceType.WA_10_RING)
        assertThat(s1).isEqualTo(10)
        assertThat(x1).isTrue()

        val impacts = listOf(
            ArrowImpact("1", 1.0, -0.5, 9, false),
            ArrowImpact("2", 1.4, -0.5, 9, false),
            ArrowImpact("3", 1.2, -0.8, 9, false),
        )
        val analysis = BallisticsEngine.analyzeGroup(impacts, distanceYards = 20, clicksPerInchAt20Yd = 20)
        assertThat(analysis.shotCount).isEqualTo(3)
        assertThat(analysis.meanXIn).isWithin(0.01).of(1.2)
        assertThat(analysis.windageMovesRight).isTrue()
        assertThat(analysis.windageClicks).isEqualTo(24)
        assertThat(analysis.elevationMovesUp).isTrue()
        assertThat(abs(analysis.extremeSpreadIn - 0.5)).isLessThan(0.1)
    }
}
