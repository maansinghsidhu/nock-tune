package com.northfield.nocktune

import com.android.billingclient.api.Purchase
import com.google.common.truth.Truth.assertThat
import com.northfield.nocktune.data.ai.PaperTuneCoach
import com.northfield.nocktune.data.ai.TearPatternPreset
import com.northfield.nocktune.data.billing.AppTier
import com.northfield.nocktune.data.billing.PlayBillingManager
import com.northfield.nocktune.domain.ArrowInput
import com.northfield.nocktune.domain.BallisticsEngine
import com.northfield.nocktune.domain.BowInput
import com.northfield.nocktune.domain.CsvSanitizer
import com.northfield.nocktune.domain.NockTuneBackupPayload
import org.junit.Test

class BillingAndAiFallbackTest {

    @Test
    fun `billing state keeps pending purchases locked and unlocks purchased`() {
        val (pendingTier, hasPending) = PlayBillingManager.evaluatePurchaseStates(
            listOf(Purchase.PurchaseState.PENDING),
            isPreviewEnabled = false,
        )
        assertThat(pendingTier).isEqualTo(AppTier.FREE)
        assertThat(hasPending).isTrue()

        val (purchasedTier, _) = PlayBillingManager.evaluatePurchaseStates(
            listOf(Purchase.PurchaseState.PURCHASED),
            isPreviewEnabled = false,
        )
        assertThat(purchasedTier).isEqualTo(AppTier.PRO)

        val (previewTier, _) = PlayBillingManager.evaluatePurchaseStates(
            emptyList(),
            isPreviewEnabled = true,
        )
        assertThat(previewTier).isEqualTo(AppTier.PRO)
    }

    @Test
    fun `offline paper tune coach returns actionable rest and cam guidance for all presets`() {
        val bow = BowInput()
        val arrow = ArrowInput()
        val telemetry = BallisticsEngine.computeArrowTelemetry(bow, arrow)
        val group = BallisticsEngine.analyzeGroup(emptyList(), 20, 20)

        TearPatternPreset.entries.forEach { preset ->
            val result = PaperTuneCoach.deterministicFallback(preset, bow, telemetry, group)
            assertThat(result.tearDirection).isEqualTo(preset.code)
            assertThat(result.restAdjustment).isNotEmpty()
            assertThat(result.camOrBraceGuidance).isNotEmpty()
            assertThat(result.isOfflineFallback).isTrue()
        }
    }

    @Test
    fun `csv sanitizer neutralizes formula injection cells`() {
        assertThat(CsvSanitizer.sanitizeCell("=CMD()")).isEqualTo("'=CMD()")
        assertThat(CsvSanitizer.sanitizeCell("+SUM(A1)")).isEqualTo("'+SUM(A1)")
        assertThat(CsvSanitizer.sanitizeCell("-10")).isEqualTo("'-10")
        assertThat(CsvSanitizer.sanitizeCell("@A1")).isEqualTo("'@A1")
        assertThat(CsvSanitizer.sanitizeCell("\tbad")).isEqualTo("'\tbad")
        assertThat(CsvSanitizer.sanitizeCell("Normal Bow")).isEqualTo("Normal Bow")
    }

    @Test
    fun `backup json decoder rejects oversized payloads`() {
        val oversized = ByteArray(CsvSanitizer.MAX_IMPORT_BYTES + 10) { 'a'.code.toByte() }
        val result = CsvSanitizer.decodeBackupJson(oversized)
        assertThat(result.isFailure).isTrue()

        val valid = CsvSanitizer.encodeBackupJson(
            NockTuneBackupPayload(
                exportedAtEpochMs = 1234L,
                bows = listOf(BowInput()),
                arrows = listOf(ArrowInput()),
                sessions = emptyList(),
            ),
        )
        val decoded = CsvSanitizer.decodeBackupJson(valid.encodeToByteArray())
        assertThat(decoded.isSuccess).isTrue()
        assertThat(decoded.getOrThrow().bows).hasSize(1)
    }
}
