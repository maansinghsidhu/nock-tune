package com.northfield.nocktune.ui.components

import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.northfield.nocktune.R
import com.northfield.nocktune.domain.ArrowInput
import com.northfield.nocktune.domain.ArrowTelemetry
import com.northfield.nocktune.domain.FocZone
import com.northfield.nocktune.domain.SpineMatchStatus
import com.northfield.nocktune.ui.theme.BrandBroadheadOrange
import com.northfield.nocktune.ui.theme.BrandSightLime

@Composable
fun ArrowBalanceBeamCanvas(
    arrow: ArrowInput,
    telemetry: ArrowTelemetry,
    modifier: Modifier = Modifier,
) {
    val haptic = LocalHapticFeedback.current
    LaunchedEffect(telemetry.focZone, telemetry.spineMatchStatus) {
        haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
    }

    val safeLen = arrow.shaftLengthIn.coerceIn(20.0, 35.0).toFloat()
    val balanceRatioTarget = (telemetry.balancePointFromNockIn.toFloat() / safeLen).coerceIn(0.15f, 0.92f)
    val animatedBalanceRatio by animateFloatAsState(
        targetValue = balanceRatioTarget,
        animationSpec = spring(stiffness = Spring.StiffnessMediumLow),
        label = "balanceRatio",
    )
    val flexFactorTarget = when (telemetry.spineMatchStatus) {
        SpineMatchStatus.STIFF -> 0.18f
        SpineMatchStatus.OPTIMAL -> 0.48f
        SpineMatchStatus.WEAK -> 0.88f
    }
    val animatedFlex by animateFloatAsState(
        targetValue = flexFactorTarget,
        animationSpec = spring(stiffness = Spring.StiffnessLow),
        label = "spineFlex",
    )

    val colors = MaterialTheme.colorScheme
    val zoneColor = when (telemetry.focZone) {
        FocZone.UNDER -> colors.error
        FocZone.TARGET -> colors.tertiary
        FocZone.HUNTING -> BrandSightLime
        FocZone.EXTREME -> BrandBroadheadOrange
    }
    val spineColor = when (telemetry.spineMatchStatus) {
        SpineMatchStatus.OPTIMAL -> BrandSightLime
        SpineMatchStatus.STIFF -> colors.tertiary
        SpineMatchStatus.WEAK -> BrandBroadheadOrange
    }

    Surface(
        modifier = modifier
            .fillMaxWidth()
            .testTag("canvas_arrow_balance_beam"),
        shape = MaterialTheme.shapes.large,
        color = colors.surfaceContainerLow,
        tonalElevation = 1.dp,
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                Text(
                    text = stringResource(R.string.balance_beam_title),
                    style = MaterialTheme.typography.titleSmall,
                    color = colors.onSurface,
                )
                Text(
                    text = when (telemetry.focZone) {
                        FocZone.UNDER -> stringResource(R.string.foc_zone_under)
                        FocZone.TARGET -> stringResource(R.string.foc_zone_target)
                        FocZone.HUNTING -> stringResource(R.string.foc_zone_hunting)
                        FocZone.EXTREME -> stringResource(R.string.foc_zone_extreme)
                    },
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = FontWeight.Bold,
                    color = if (telemetry.focZone == FocZone.HUNTING) colors.primary else zoneColor,
                )
            }

            Canvas(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(128.dp)
                    .padding(top = 8.dp),
            ) {
                val padX = 28.dp.toPx()
                val shaftStart = padX
                val shaftEnd = size.width - padX
                val shaftWidth = (shaftEnd - shaftStart).coerceAtLeast(40f)
                val shaftY = size.height * 0.42f

                // Dashed geometric midpoint L/2
                val midX = shaftStart + shaftWidth * 0.5f
                drawLine(
                    color = colors.outline,
                    start = Offset(midX, 8.dp.toPx()),
                    end = Offset(midX, shaftY + 26.dp.toPx()),
                    strokeWidth = 1.5.dp.toPx(),
                    pathEffect = PathEffect.dashPathEffect(floatArrayOf(8f, 6f)),
                )

                // Dynamic spine bend arc behind shaft
                val sagPx = animatedFlex * 18.dp.toPx()
                val bendPath = Path().apply {
                    moveTo(shaftStart, shaftY)
                    quadraticTo(midX, shaftY - sagPx, shaftEnd, shaftY)
                }
                drawPath(
                    path = bendPath,
                    color = spineColor.copy(alpha = 0.55f),
                    style = Stroke(width = 2.5.dp.toPx(), cap = StrokeCap.Round),
                )

                // Main carbon shaft
                drawLine(
                    color = colors.onSurface,
                    start = Offset(shaftStart, shaftY),
                    end = Offset(shaftEnd, shaftY),
                    strokeWidth = 5.dp.toPx(),
                    cap = StrokeCap.Round,
                )

                // Vanes near nock (left)
                val vaneX = shaftStart + shaftWidth * 0.08f
                val vanePathTop = Path().apply {
                    moveTo(vaneX, shaftY - 2.dp.toPx())
                    lineTo(vaneX + 18.dp.toPx(), shaftY - 12.dp.toPx())
                    lineTo(vaneX + 24.dp.toPx(), shaftY - 2.dp.toPx())
                    close()
                }
                drawPath(vanePathTop, color = BrandSightLime)
                val vanePathBot = Path().apply {
                    moveTo(vaneX, shaftY + 2.dp.toPx())
                    lineTo(vaneX + 18.dp.toPx(), shaftY + 12.dp.toPx())
                    lineTo(vaneX + 24.dp.toPx(), shaftY + 2.dp.toPx())
                    close()
                }
                drawPath(vanePathBot, color = BrandSightLime)

                // Broadhead / field point at right tip
                val tipPath = Path().apply {
                    moveTo(shaftEnd + 16.dp.toPx(), shaftY)
                    lineTo(shaftEnd - 4.dp.toPx(), shaftY - 9.dp.toPx())
                    lineTo(shaftEnd - 4.dp.toPx(), shaftY + 9.dp.toPx())
                    close()
                }
                drawPath(tipPath, color = BrandBroadheadOrange)

                // Animated balance fulcrum triangle under balance point
                val fulcrumX = shaftStart + shaftWidth * animatedBalanceRatio
                val fulcrumPath = Path().apply {
                    moveTo(fulcrumX, shaftY + 4.dp.toPx())
                    lineTo(fulcrumX - 9.dp.toPx(), shaftY + 22.dp.toPx())
                    lineTo(fulcrumX + 9.dp.toPx(), shaftY + 22.dp.toPx())
                    close()
                }
                drawPath(fulcrumPath, color = zoneColor)

                // FOC Zone gauge bar at bottom
                val barTop = size.height - 18.dp.toPx()
                val barH = 10.dp.toPx()
                val segs = listOf(
                    0.26f to colors.error.copy(alpha = 0.7f),
                    0.22f to colors.tertiary.copy(alpha = 0.7f),
                    0.32f to BrandSightLime.copy(alpha = 0.85f),
                    0.20f to BrandBroadheadOrange.copy(alpha = 0.8f),
                )
                var curX = shaftStart
                segs.forEach { (frac, col) ->
                    val w = shaftWidth * frac
                    drawRoundRect(
                        color = col,
                        topLeft = Offset(curX, barTop),
                        size = Size(w - 2.dp.toPx(), barH),
                        cornerRadius = CornerRadius(3.dp.toPx(), 3.dp.toPx()),
                    )
                    curX += w
                }

                // Current FOC pip along 0%..25% scale
                val focNorm = (telemetry.focPercent.toFloat() / 25f).coerceIn(0f, 1f)
                val pipX = shaftStart + shaftWidth * focNorm
                drawCircle(
                    color = colors.onSurface,
                    radius = 6.dp.toPx(),
                    center = Offset(pipX, barTop + barH / 2f),
                )
                drawCircle(
                    color = Color.White,
                    radius = 2.5.dp.toPx(),
                    center = Offset(pipX, barTop + barH / 2f),
                )
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                Text(
                    text = stringResource(R.string.beam_nock_label),
                    style = MaterialTheme.typography.labelSmall,
                    color = colors.onSurfaceVariant,
                )
                Text(
                    text = stringResource(R.string.beam_midpoint_label),
                    style = MaterialTheme.typography.labelSmall,
                    color = colors.onSurfaceVariant,
                )
                Text(
                    text = stringResource(R.string.beam_point_label),
                    style = MaterialTheme.typography.labelSmall,
                    color = colors.onSurfaceVariant,
                )
            }
        }
    }
}
