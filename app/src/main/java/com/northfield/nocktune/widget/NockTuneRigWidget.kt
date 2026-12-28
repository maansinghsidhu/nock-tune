package com.northfield.nocktune.widget

import android.content.Context
import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.glance.GlanceId
import androidx.glance.GlanceModifier
import androidx.glance.GlanceTheme
import androidx.glance.action.actionStartActivity
import androidx.glance.action.clickable
import androidx.glance.appwidget.GlanceAppWidget
import androidx.glance.appwidget.GlanceAppWidgetReceiver
import androidx.glance.appwidget.provideContent
import androidx.glance.background
import androidx.glance.layout.Alignment
import androidx.glance.layout.Column
import androidx.glance.layout.Row
import androidx.glance.layout.Spacer
import androidx.glance.layout.fillMaxSize
import androidx.glance.layout.fillMaxWidth
import androidx.glance.layout.height
import androidx.glance.layout.padding
import androidx.glance.text.FontWeight
import androidx.glance.text.Text
import androidx.glance.text.TextStyle
import com.northfield.nocktune.MainActivity
import com.northfield.nocktune.R
import com.northfield.nocktune.data.local.NockTuneDatabase
import com.northfield.nocktune.data.local.PreferencesRepository
import com.northfield.nocktune.domain.ArrowInput
import com.northfield.nocktune.domain.BallisticsEngine
import com.northfield.nocktune.domain.BowInput
import com.northfield.nocktune.domain.SightAnchorConfig
import kotlinx.coroutines.flow.first
import java.util.Locale

class NockTuneRigWidget : GlanceAppWidget() {

    override suspend fun provideGlance(context: Context, id: GlanceId) {
        val prefs = PreferencesRepository(context).getSnapshot()
        val dao = NockTuneDatabase.getInstance(context).dao()
        val bows = runCatching { dao.observeBows().first() }.getOrDefault(emptyList())
        val arrows = runCatching { dao.observeArrows().first() }.getOrDefault(emptyList())

        val bow = bows.firstOrNull { it.id == prefs.activeBowId }?.toDomain()
            ?: bows.firstOrNull()?.toDomain()
            ?: BowInput()
        val arrow = arrows.firstOrNull { it.id == prefs.activeArrowId }?.toDomain()
            ?: arrows.firstOrNull()?.toDomain()
            ?: ArrowInput()

        val telemetry = BallisticsEngine.computeArrowTelemetry(
            bow = bow,
            arrow = arrow,
            coldPreset = prefs.coldPreset,
            coldDropEnabled = prefs.coldDropEnabled,
        )
        val anchor = SightAnchorConfig(
            mark20YdMm = prefs.mark20YdMm,
            mark60YdMm = prefs.mark60YdMm,
            unitIsMeters = prefs.unitIsMeters,
            coldPreset = prefs.coldPreset,
            coldDropEnabled = prefs.coldDropEnabled,
        )
        val ticks = BallisticsEngine.generateSightTape(anchor, telemetry, bow)
        val unitLabel = if (prefs.unitIsMeters) {
            context.getString(R.string.unit_m)
        } else {
            context.getString(R.string.unit_yd)
        }
        val d20 = ticks.firstOrNull { it.distance == (if (prefs.unitIsMeters) 18 else 20) }?.dropFromAnchorMm ?: 0.0
        val d40 = ticks.firstOrNull { it.distance == (if (prefs.unitIsMeters) 36 else 40) }?.dropFromAnchorMm ?: 0.0
        val d60 = ticks.firstOrNull { it.distance == (if (prefs.unitIsMeters) 55 else 60) }?.dropFromAnchorMm ?: 0.0

        val headerTitle = context.getString(R.string.widget_rig_header, bow.name)
        val arrowSummary = context.getString(
            R.string.widget_arrow_summary,
            String.format(Locale.US, "%.0f", telemetry.totalGrains),
            String.format(Locale.US, "%.1f", telemetry.focPercent),
            telemetry.spineMatchStatus.name,
        )
        val sightSummary = context.getString(
            R.string.widget_sight_marks,
            unitLabel,
            String.format(Locale.US, "%.1f", d20),
            String.format(Locale.US, "%.1f", d40),
            String.format(Locale.US, "%.1f", d60),
        )

        provideContent {
            GlanceTheme {
                WidgetCard(
                    headerTitle = headerTitle,
                    arrowName = arrow.name,
                    arrowSummary = arrowSummary,
                    sightSummary = sightSummary,
                )
            }
        }
    }

    @Composable
    private fun WidgetCard(
        headerTitle: String,
        arrowName: String,
        arrowSummary: String,
        sightSummary: String,
    ) {
        Column(
            modifier = GlanceModifier
                .fillMaxSize()
                .background(GlanceTheme.colors.surface)
                .padding(12.dp)
                .clickable(actionStartActivity<MainActivity>()),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Row(modifier = GlanceModifier.fillMaxWidth()) {
                Text(
                    text = headerTitle,
                    style = TextStyle(
                        color = GlanceTheme.colors.primary,
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Bold,
                    ),
                )
            }
            Spacer(modifier = GlanceModifier.height(4.dp))
            Text(
                text = arrowName,
                style = TextStyle(
                    color = GlanceTheme.colors.onSurface,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Medium,
                ),
            )
            Spacer(modifier = GlanceModifier.height(4.dp))
            Text(
                text = arrowSummary,
                style = TextStyle(
                    color = GlanceTheme.colors.onSurfaceVariant,
                    fontSize = 12.sp,
                ),
            )
            Spacer(modifier = GlanceModifier.height(4.dp))
            Text(
                text = sightSummary,
                style = TextStyle(
                    color = GlanceTheme.colors.secondary,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold,
                ),
            )
        }
    }
}

class NockTuneWidgetReceiver : GlanceAppWidgetReceiver() {
    override val glanceAppWidget: GlanceAppWidget = NockTuneRigWidget()
}
