package com.northfield.nocktune.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.northfield.nocktune.R
import com.northfield.nocktune.domain.SightTickMark
import com.northfield.nocktune.ui.theme.BrandBroadheadOrange
import com.northfield.nocktune.ui.theme.BrandSightLime

@Composable
fun SightTapeScaleCanvas(
    ticks: List<SightTickMark>,
    unitLabel: String,
    modifier: Modifier = Modifier,
) {
    val colors = MaterialTheme.colorScheme
    Surface(
        modifier = modifier
            .fillMaxWidth()
            .testTag("canvas_sight_tape_preview"),
        shape = MaterialTheme.shapes.large,
        color = colors.surfaceContainerLow,
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Text(
                text = stringResource(R.string.calibration_ruler_title),
                style = MaterialTheme.typography.titleSmall,
                color = colors.onSurface,
            )

            Canvas(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(172.dp)
                    .padding(top = 10.dp),
            ) {
                val padX = 12.dp.toPx()
                val usableW = (size.width - padX * 2f).coerceAtLeast(80f)

                // Top 50mm / 2-inch calibration bar preview
                val calBarTop = 4.dp.toPx()
                val calBarH = 22.dp.toPx()
                drawRect(
                    color = colors.primary,
                    topLeft = Offset(padX, calBarTop),
                    size = Size(usableW * 0.65f, calBarH),
                    style = Stroke(width = 2.dp.toPx()),
                )
                for (i in 0..10) {
                    val tx = padX + (usableW * 0.65f) * (i / 10f)
                    val th = if (i % 2 == 0) calBarH else calBarH * 0.55f
                    drawLine(
                        color = colors.onSurface,
                        start = Offset(tx, calBarTop),
                        end = Offset(tx, calBarTop + th),
                        strokeWidth = 1.4.dp.toPx(),
                    )
                }

                // Sight Tape horizontal scale ribbon
                val tapeTop = 48.dp.toPx()
                val tapeH = 68.dp.toPx()
                drawRect(
                    color = colors.surface,
                    topLeft = Offset(padX, tapeTop),
                    size = Size(usableW, tapeH),
                )
                drawRect(
                    color = colors.outline,
                    topLeft = Offset(padX, tapeTop),
                    size = Size(usableW, tapeH),
                    style = Stroke(width = 1.5.dp.toPx()),
                )

                val maxDrop = (ticks.lastOrNull()?.dropFromAnchorMm ?: 70.0).coerceAtLeast(1.0)
                ticks.forEach { tick ->
                    val frac = (tick.dropFromAnchorMm / maxDrop).toFloat().coerceIn(0f, 1f)
                    val tx = padX + 8.dp.toPx() + (usableW - 16.dp.toPx()) * frac
                    val isMajor = tick.distance % 10 == 0
                    val isMid = tick.distance % 5 == 0
                    val lineLen = when {
                        isMajor -> tapeH * 0.72f
                        isMid -> tapeH * 0.48f
                        else -> tapeH * 0.28f
                    }
                    drawLine(
                        color = if (isMajor) BrandBroadheadOrange else colors.onSurface,
                        start = Offset(tx, tapeTop),
                        end = Offset(tx, tapeTop + lineLen),
                        strokeWidth = if (isMajor) 2.2.dp.toPx() else 1.dp.toPx(),
                    )
                }

                // Sight needle indicator at 40yd/m mark
                val midTick = ticks.firstOrNull { it.distance == 40 } ?: ticks.getOrNull(ticks.size / 3)
                if (midTick != null) {
                    val frac = (midTick.dropFromAnchorMm / maxDrop).toFloat().coerceIn(0f, 1f)
                    val nx = padX + 8.dp.toPx() + (usableW - 16.dp.toPx()) * frac
                    drawLine(
                        color = BrandSightLime,
                        start = Offset(nx, tapeTop - 8.dp.toPx()),
                        end = Offset(nx, tapeTop + tapeH + 10.dp.toPx()),
                        strokeWidth = 3.dp.toPx(),
                    )
                }
            }

            Text(
                text = if (ticks.isNotEmpty()) {
                    "${ticks.first().distance}–${ticks.last().distance} $unitLabel"
                } else {
                    unitLabel
                },
                style = MaterialTheme.typography.labelMedium,
                color = colors.onSurfaceVariant,
            )
        }
    }
}
