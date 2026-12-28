package com.northfield.nocktune.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.gestures.calculatePan
import androidx.compose.foundation.gestures.calculateZoom
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.input.pointer.positionChanged
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import com.northfield.nocktune.domain.ArrowImpact
import com.northfield.nocktune.domain.GroupAnalysis
import com.northfield.nocktune.domain.TargetFaceType
import com.northfield.nocktune.ui.theme.BrandBroadheadOrange
import com.northfield.nocktune.ui.theme.BrandSightLime
import kotlin.math.min

@Composable
fun TargetFacePlotCanvas(
    faceType: TargetFaceType,
    impacts: List<ArrowImpact>,
    analysis: GroupAnalysis,
    zoom: Float,
    panOffset: Offset,
    reticleXIn: Float,
    reticleYIn: Float,
    onTransform: (zoomDelta: Float, panDelta: Offset) -> Unit,
    onTapImpact: (xInches: Double, yInches: Double) -> Unit,
    modifier: Modifier = Modifier,
) {
    val haptic = LocalHapticFeedback.current
    val colors = MaterialTheme.colorScheme
    val maxInchesRadius = 8.2f

    Canvas(
        modifier = modifier
            .fillMaxWidth()
            .height(290.dp)
            .clipToBounds()
            .testTag("canvas_target_face")
            .pointerInput(zoom, faceType) {
                awaitEachGesture {
                    awaitFirstDown(requireUnconsumed = false)
                    do {
                        val event = awaitPointerEvent()
                        val pointerCount = event.changes.count { it.pressed }
                        val zoomChange = event.calculateZoom()
                        val panChange = event.calculatePan()
                        val shouldHandleTransform = pointerCount >= 2 || zoom > 1.01f
                        if (shouldHandleTransform && (zoomChange != 1f || panChange != Offset.Zero)) {
                            onTransform(zoomChange, panChange)
                            event.changes.forEach { change ->
                                if (change.positionChanged()) change.consume()
                            }
                        }
                    } while (event.changes.any { it.pressed })
                }
            }
            .pointerInput(zoom, panOffset, faceType) {
                detectTapGestures { tap ->
                    val baseScalePx = min(size.width, size.height) / (maxInchesRadius * 2f)
                    val effectiveScale = baseScalePx * zoom
                    val cx = size.width / 2f + panOffset.x
                    val cy = size.height / 2f + panOffset.y
                    val xIn = ((tap.x - cx) / effectiveScale).toDouble().coerceIn(-8.0, 8.0)
                    val yIn = ((tap.y - cy) / effectiveScale).toDouble().coerceIn(-8.0, 8.0)
                    haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                    onTapImpact(xIn, yIn)
                }
            },
    ) {
        drawRect(color = colors.surfaceContainerLowest)

        val baseScalePx = min(size.width, size.height) / (maxInchesRadius * 2f)
        val scalePx = baseScalePx * zoom
        val origin = Offset(size.width / 2f + panOffset.x, size.height / 2f + panOffset.y)

        when (faceType) {
            TargetFaceType.WA_10_RING -> drawWa10Ring(origin, scalePx)
            TargetFaceType.NFAA_5_SPOT -> drawNfaa5Spot(origin, scalePx)
            TargetFaceType.VEGAS_3_RING -> drawVegas3Ring(origin, scalePx)
        }

        if (analysis.shotCount > 0) {
            val meanCenter = Offset(
                origin.x + analysis.meanXIn.toFloat() * scalePx,
                origin.y + analysis.meanYIn.toFloat() * scalePx,
            )
            if (analysis.extremeSpreadIn > 0.05) {
                drawCircle(
                    color = BrandBroadheadOrange.copy(alpha = 0.55f),
                    radius = (analysis.extremeSpreadIn.toFloat() / 2f) * scalePx,
                    center = meanCenter,
                    style = Stroke(
                        width = 1.5.dp.toPx(),
                        pathEffect = PathEffect.dashPathEffect(floatArrayOf(10f, 8f)),
                    ),
                )
            }

            val caliperRadiusPx = (analysis.meanRadiusIn.toFloat().coerceAtLeast(0.25f)) * scalePx
            drawCircle(
                color = BrandSightLime,
                radius = caliperRadiusPx,
                center = meanCenter,
                style = Stroke(width = 2.5.dp.toPx()),
            )
            drawLine(
                color = BrandSightLime,
                start = origin,
                end = meanCenter,
                strokeWidth = 2.dp.toPx(),
                pathEffect = PathEffect.dashPathEffect(floatArrayOf(8f, 6f)),
            )
            val ch = 9.dp.toPx()
            drawLine(
                color = BrandSightLime,
                start = Offset(meanCenter.x - ch, meanCenter.y),
                end = Offset(meanCenter.x + ch, meanCenter.y),
                strokeWidth = 2.5.dp.toPx(),
            )
            drawLine(
                color = BrandSightLime,
                start = Offset(meanCenter.x, meanCenter.y - ch),
                end = Offset(meanCenter.x, meanCenter.y + ch),
                strokeWidth = 2.5.dp.toPx(),
            )
        }

        impacts.forEachIndexed { idx, impact ->
            val pt = Offset(
                origin.x + impact.xInches.toFloat() * scalePx,
                origin.y + impact.yInches.toFloat() * scalePx,
            )
            val isLatest = idx == impacts.lastIndex
            drawCircle(color = Color.Black, radius = if (isLatest) 7.dp.toPx() else 5.5.dp.toPx(), center = pt)
            drawCircle(
                color = if (isLatest) BrandBroadheadOrange else BrandSightLime,
                radius = if (isLatest) 4.5.dp.toPx() else 3.5.dp.toPx(),
                center = pt,
            )
        }

        val retPos = Offset(origin.x + reticleXIn * scalePx, origin.y + reticleYIn * scalePx)
        val rSize = 11.dp.toPx()
        drawCircle(color = colors.onSurface, radius = rSize, center = retPos, style = Stroke(width = 1.6.dp.toPx()))
        drawLine(
            color = colors.onSurface,
            start = Offset(retPos.x - rSize - 4.dp.toPx(), retPos.y),
            end = Offset(retPos.x + rSize + 4.dp.toPx(), retPos.y),
            strokeWidth = 1.4.dp.toPx(),
        )
        drawLine(
            color = colors.onSurface,
            start = Offset(retPos.x, retPos.y - rSize - 4.dp.toPx()),
            end = Offset(retPos.x, retPos.y + rSize + 4.dp.toPx()),
            strokeWidth = 1.4.dp.toPx(),
        )
    }
}

private fun DrawScope.drawWa10Ring(origin: Offset, scalePx: Float) {
    val rings = listOf(
        7.8f to Color(0xFFF3F4F6),
        6.24f to Color(0xFF1F2937),
        4.68f to Color(0xFF0284C7),
        3.12f to Color(0xFFDC2626),
        1.56f to Color(0xFFFACC15),
    )
    rings.forEach { (rIn, fill) ->
        drawCircle(color = fill, radius = rIn * scalePx, center = origin)
        drawCircle(
            color = Color(0xFF111827).copy(alpha = 0.55f),
            radius = rIn * scalePx,
            center = origin,
            style = Stroke(width = 1.dp.toPx()),
        )
    }
    drawCircle(color = Color(0xFF78350F), radius = 0.78f * scalePx, center = origin, style = Stroke(width = 1.dp.toPx()))
    drawCircle(color = Color(0xFF78350F), radius = 0.39f * scalePx, center = origin, style = Stroke(width = 1.dp.toPx()))
}

private fun DrawScope.drawNfaa5Spot(origin: Offset, scalePx: Float) {
    val centers = listOf(0f to 0f, -3.6f to -3.6f, 3.6f to -3.6f, -3.6f to 3.6f, 3.6f to 3.6f)
    centers.forEach { (cx, cy) ->
        val c = Offset(origin.x + cx * scalePx, origin.y + cy * scalePx)
        drawCircle(color = Color(0xFF1E3A8A), radius = 3.25f * scalePx, center = c)
        drawCircle(color = Color(0xFFF8FAFC), radius = 0.65f * scalePx, center = c)
        drawCircle(color = Color(0xFF0F172A), radius = 1.95f * scalePx, center = c, style = Stroke(width = 1.dp.toPx()))
        drawCircle(color = Color(0xFF1E3A8A), radius = 0.35f * scalePx, center = c, style = Stroke(width = 1.dp.toPx()))
    }
}

private fun DrawScope.drawVegas3Ring(origin: Offset, scalePx: Float) {
    val centers = listOf(0f to -2.8f, -2.9f to 2.2f, 2.9f to 2.2f)
    centers.forEach { (cx, cy) ->
        val c = Offset(origin.x + cx * scalePx, origin.y + cy * scalePx)
        drawCircle(color = Color(0xFF0284C7), radius = 3.12f * scalePx, center = c)
        drawCircle(color = Color(0xFFDC2626), radius = 2.34f * scalePx, center = c)
        drawCircle(color = Color(0xFFFACC15), radius = 1.56f * scalePx, center = c)
        drawCircle(color = Color(0xFF78350F), radius = 0.78f * scalePx, center = c, style = Stroke(width = 1.dp.toPx()))
        drawCircle(color = Color(0xFF78350F), radius = 0.39f * scalePx, center = c, style = Stroke(width = 1.dp.toPx()))
    }
}
