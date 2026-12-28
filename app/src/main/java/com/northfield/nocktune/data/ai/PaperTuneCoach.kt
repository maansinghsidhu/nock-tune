package com.northfield.nocktune.data.ai

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.net.Uri
import com.google.firebase.Firebase
import com.google.firebase.FirebaseApp
import com.google.firebase.ai.ai
import com.google.firebase.ai.type.GenerativeBackend
import com.google.firebase.ai.type.Schema
import com.google.firebase.ai.type.content
import com.google.firebase.ai.type.generationConfig
import com.northfield.nocktune.domain.ArrowTelemetry
import com.northfield.nocktune.domain.BowInput
import com.northfield.nocktune.domain.GroupAnalysis
import com.northfield.nocktune.domain.SpineMatchStatus
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.Json

@Serializable
data class PaperTuneDiagnosis(
    val tearDirection: String,
    val severity: String,
    val restAdjustment: String,
    val camOrBraceGuidance: String,
    val broadheadBiasSummary: String,
    val confidenceNote: String,
    val isOfflineFallback: Boolean = false,
)

enum class TearPatternPreset(val labelKey: String, val code: String) {
    NOCK_HIGH("nock_high", "NOCK_HIGH"),
    NOCK_LOW("nock_low", "NOCK_LOW"),
    NOCK_LEFT("nock_left", "NOCK_LEFT"),
    NOCK_RIGHT("nock_right", "NOCK_RIGHT"),
    BULLET_HOLE("bullet_hole", "BULLET_HOLE"),
}

class PaperTuneCoach(private val context: Context) {

    private val json = Json { ignoreUnknownKeys = true }

    private val responseSchema = Schema.obj(
        properties = mapOf(
            "tearDirection" to Schema.string("Tear direction: NOCK_HIGH, NOCK_LOW, NOCK_LEFT, NOCK_RIGHT, or BULLET_HOLE"),
            "severity" to Schema.string("Tear magnitude: MINOR, MODERATE, SEVERE, or TUNED"),
            "restAdjustment" to Schema.string("Concrete arrow rest or nock point micro-adjustment in mm or 1/32 inch"),
            "camOrBraceGuidance" to Schema.string("Cam lean, yoke twist, or brace height tuning guidance"),
            "broadheadBiasSummary" to Schema.string("Predicted broadhead vs field-point group bias and sight/rest chase action"),
            "confidenceNote" to Schema.string("Brief note on photo clarity or ballistic confidence"),
        ),
        description = "Structured paper-tuning and broadhead group adjustment plan",
    )

    suspend fun analyzePaperTune(
        imageUri: Uri?,
        selectedPattern: TearPatternPreset,
        bow: BowInput,
        telemetry: ArrowTelemetry,
        groupAnalysis: GroupAnalysis,
    ): PaperTuneDiagnosis = withContext(Dispatchers.IO) {
        val bitmap = imageUri?.let { decodeScaledBitmap(it) }
        val firebaseAvailable = runCatching { FirebaseApp.getApps(context).isNotEmpty() }
            .getOrDefault(false)

        if (!firebaseAvailable) {
            return@withContext deterministicFallback(selectedPattern, bow, telemetry, groupAnalysis)
        }

        val remoteResult = runCatching {
            val model = Firebase.ai(backend = GenerativeBackend.googleAI()).generativeModel(
                modelName = "gemini-2.5-flash",
                generationConfig = generationConfig {
                    responseMimeType = "application/json"
                    responseSchema = this@PaperTuneCoach.responseSchema
                },
            )
            val promptText = buildString {
                appendLine(
                    "You are an elite archery bow technician analyzing a paper-tune tear " +
                        "or broadhead group target.",
                )
                appendLine(
                    "Bow: ${bow.name} (${bow.bowType.name}), ${bow.drawWeightLbs} lbs, " +
                        "${bow.drawLengthIn} in, IBO ${bow.iboSpeedFps} fps.",
                )
                appendLine(
                    "Arrow: ${telemetry.totalGrains.toInt()} gr total, " +
                        "FOC ${"%.1f".format(telemetry.focPercent)}%, " +
                        "Spine ${telemetry.spineMatchStatus.name} (rec ${telemetry.recommendedSpine}).",
                )
                appendLine("Selected observation pattern: ${selectedPattern.code}.")
                if (groupAnalysis.shotCount > 0) {
                    appendLine(
                        "Current group: ${groupAnalysis.shotCount} shots, " +
                            "mean radius ${"%.2f".format(groupAnalysis.meanRadiusIn)} in, " +
                            "windage ${groupAnalysis.windageClicks} clicks, " +
                            "elevation ${groupAnalysis.elevationClicks} clicks.",
                    )
                }
                appendLine("Return concise actionable mechanical tuning guidance as JSON matching the schema.")
            }

            val response = if (bitmap != null) {
                model.generateContent(
                    content {
                        image(bitmap)
                        text(promptText)
                    },
                )
            } else {
                model.generateContent(promptText)
            }

            val rawJson = response.text?.trim().orEmpty()
            val parsed = json.decodeFromString<PaperTuneDiagnosis>(rawJson)
            parsed.copy(isOfflineFallback = false)
        }

        remoteResult.getOrElse {
            deterministicFallback(selectedPattern, bow, telemetry, groupAnalysis)
        }
    }

    private fun decodeScaledBitmap(uri: Uri): Bitmap? = runCatching {
        context.contentResolver.openInputStream(uri)?.use { stream ->
            val bytes = stream.readBytes()
            if (bytes.size > 4_000_000) return null
            val opts = BitmapFactory.Options().apply { inSampleSize = 2 }
            BitmapFactory.decodeByteArray(bytes, 0, bytes.size, opts)
        }
    }.getOrNull()

    companion object {
        fun deterministicFallback(
            pattern: TearPatternPreset,
            bow: BowInput,
            telemetry: ArrowTelemetry,
            groupAnalysis: GroupAnalysis,
        ): PaperTuneDiagnosis {
            val spineHint = when (telemetry.spineMatchStatus) {
                SpineMatchStatus.WEAK ->
                    "Arrow spine reads weak (${telemetry.spineDeltaPct.toInt()}%); " +
                        "drop point mass by 25gr or shorten shaft 0.5\"."
                SpineMatchStatus.STIFF ->
                    "Arrow spine reads stiff; add 25gr point/insert mass or raise draw weight 2 lbs."
                SpineMatchStatus.OPTIMAL ->
                    "Dynamic spine matches draw force within optimal window."
            }

            val (restAdj, camAdj) = when (pattern) {
                TearPatternPreset.NOCK_HIGH ->
                    "Raise arrow rest 1.5 mm (1/16\") OR lower D-loop / nocking point 1.5 mm." to
                        "Verify bottom cam timing hits draw stops simultaneously; check drop-away cord timing."
                TearPatternPreset.NOCK_LOW ->
                    "Lower arrow rest 1.5 mm (1/16\") OR raise nocking point 1.5 mm." to
                        "Inspect top cam sync and verify launcher clears fletching without bounce."
                TearPatternPreset.NOCK_LEFT ->
                    "Move rest RIGHT 1.0 mm (RH shooter: chase the point; LH: move left)." to
                        "Add 1/2 twist to left yoke leg if centershot stays outside 13/16\"; $spineHint"
                TearPatternPreset.NOCK_RIGHT ->
                    "Move rest LEFT 1.0 mm (RH shooter: move toward riser; LH: move right)." to
                        "Check grip torque and add 1/2 twist to right yoke leg if tear persists; $spineHint"
                TearPatternPreset.BULLET_HOLE ->
                    "Bullet hole verified — lock rest lockdown screws and witness-mark centershot." to
                        "Hold brace height (${bow.braceHeightIn}\") and verify broadhead flight at 40 yds."
            }

            val bhSummary = if (groupAnalysis.shotCount > 0) {
                val hDir = if (groupAnalysis.windageMovesRight) "R" else "L"
                val vDir = if (groupAnalysis.elevationMovesUp) "U" else "D"
                "Group mean radius ${"%.2f".format(groupAnalysis.meanRadiusIn)} in. " +
                    "Sight correction: $hDir ${groupAnalysis.windageClicks} clicks, " +
                    "$vDir ${groupAnalysis.elevationClicks} clicks."
            } else {
                "Plot 3+ broadhead and field-point arrows at 30 yd to compute exact broadhead divergence."
            }

            return PaperTuneDiagnosis(
                tearDirection = pattern.code,
                severity = if (pattern == TearPatternPreset.BULLET_HOLE) "TUNED" else "MODERATE",
                restAdjustment = restAdj,
                camOrBraceGuidance = camAdj,
                broadheadBiasSummary = bhSummary,
                confidenceNote = "Offline Ballistic Rule Engine (${bow.bowType.name} • ${telemetry.focPercent.toInt()}% FOC)",
                isOfflineFallback = true,
            )
        }
    }
}
