package com.northfield.nocktune.domain

import kotlinx.serialization.Serializable
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json
import java.util.Locale

@Serializable
data class NockTuneBackupPayload(
    val schemaVersion: Int = 1,
    val exportedAtEpochMs: Long,
    val bows: List<BowInput>,
    val arrows: List<ArrowInput>,
    val sessions: List<SavedTargetSession>,
)

object CsvSanitizer {
    const val MAX_IMPORT_BYTES = 512_000
    const val MAX_IMPORT_RECORDS = 500

    private val dangerousStartChars = setOf('=', '+', '-', '@', '\t', '\r')
    private val json = Json {
        ignoreUnknownKeys = true
        prettyPrint = true
    }

    fun sanitizeCell(raw: String): String {
        val trimmedStart = raw.trimStart()
        val needsPrefix = raw.firstOrNull()?.let { it in dangerousStartChars } == true ||
            trimmedStart.firstOrNull()?.let { it in dangerousStartChars } == true
        val safe = if (needsPrefix) "'$raw" else raw
        val escaped = safe.replace("\"", "\"\"")
        return if (
            escaped.contains(',') ||
            escaped.contains('"') ||
            escaped.contains('\n') ||
            escaped.contains('\r')
        ) {
            "\"$escaped\""
        } else {
            escaped
        }
    }

    fun formatArrowRecipesCsv(
        bow: BowInput,
        arrows: List<Pair<ArrowInput, ArrowTelemetry>>,
    ): String = buildString {
        appendLine(
            "bow_name,bow_type,draw_weight_lbs,arrow_name,shaft_length_in," +
                "shaft_gpi,shaft_spine,point_gr,insert_gr,total_gr,foc_pct,est_fps,ke_ftlb,spine_status",
        )
        arrows.forEach { (arrow, t) ->
            val row = listOf(
                sanitizeCell(bow.name),
                sanitizeCell(bow.bowType.name),
                String.format(Locale.US, "%.1f", bow.drawWeightLbs),
                sanitizeCell(arrow.name),
                String.format(Locale.US, "%.2f", arrow.shaftLengthIn),
                String.format(Locale.US, "%.2f", arrow.shaftGpi),
                arrow.shaftSpine.toString(),
                String.format(Locale.US, "%.1f", arrow.pointGrains),
                String.format(Locale.US, "%.1f", arrow.insertGrains),
                String.format(Locale.US, "%.1f", t.totalGrains),
                String.format(Locale.US, "%.2f", t.focPercent),
                String.format(Locale.US, "%.1f", t.estSpeedFps),
                String.format(Locale.US, "%.1f", t.kineticEnergyFtLb),
                sanitizeCell(t.spineMatchStatus.name),
            )
            appendLine(row.joinToString(","))
        }
    }

    fun formatSightTapeCsv(
        bowName: String,
        arrowName: String,
        unitLabel: String,
        ticks: List<SightTickMark>,
    ): String = buildString {
        appendLine("bow_name,arrow_name,distance_$unitLabel,drop_from_anchor_mm,gap_from_prev_mm")
        ticks.forEach { tick ->
            appendLine(
                listOf(
                    sanitizeCell(bowName),
                    sanitizeCell(arrowName),
                    tick.distance.toString(),
                    String.format(Locale.US, "%.2f", tick.dropFromAnchorMm),
                    String.format(Locale.US, "%.2f", tick.gapFromPrevMm),
                ).joinToString(","),
            )
        }
    }

    fun encodeBackupJson(payload: NockTuneBackupPayload): String {
        val bounded = payload.copy(
            bows = payload.bows.take(MAX_IMPORT_RECORDS),
            arrows = payload.arrows.take(MAX_IMPORT_RECORDS),
            sessions = payload.sessions.take(MAX_IMPORT_RECORDS),
        )
        return json.encodeToString(bounded)
    }

    fun decodeBackupJson(rawBytes: ByteArray): Result<NockTuneBackupPayload> {
        if (rawBytes.size > MAX_IMPORT_BYTES) {
            return Result.failure(IllegalArgumentException("Backup exceeds 500KB safety limit"))
        }
        return runCatching {
            val decoded = json.decodeFromString<NockTuneBackupPayload>(rawBytes.decodeToString())
            require(
                decoded.bows.size <= MAX_IMPORT_RECORDS &&
                    decoded.arrows.size <= MAX_IMPORT_RECORDS &&
                    decoded.sessions.size <= MAX_IMPORT_RECORDS,
            ) {
                "Backup exceeds 500-record safety limit"
            }
            decoded
        }
    }
}
