package com.northfield.nocktune.print

import android.content.Context
import android.graphics.Color
import android.graphics.Paint
import android.graphics.Typeface
import android.os.Bundle
import android.os.CancellationSignal
import android.os.ParcelFileDescriptor
import android.print.PageRange
import android.print.PrintAttributes
import android.print.PrintDocumentAdapter
import android.print.PrintDocumentInfo
import android.print.PrintManager
import android.print.pdf.PrintedPdfDocument
import com.northfield.nocktune.domain.ArrowInput
import com.northfield.nocktune.domain.ArrowTelemetry
import com.northfield.nocktune.domain.BowInput
import com.northfield.nocktune.domain.SightTickMark
import java.io.FileOutputStream
import java.util.Locale

object SightTapePrintLauncher {

    // Android PDF canvas uses 72 points per inch = 2.83464567 points per mm
    const val PT_PER_MM = 72.0f / 25.4f
    const val PT_PER_INCH = 72.0f

    fun launchPrintJob(
        context: Context,
        bow: BowInput,
        arrow: ArrowInput,
        telemetry: ArrowTelemetry,
        unitLabel: String,
        ticks: List<SightTickMark>,
    ) {
        val printManager = context.getSystemService(Context.PRINT_SERVICE) as? PrintManager ?: return
        val jobName = "NockTune Sight Tape - ${bow.name}"
        val adapter = SightTapePrintAdapter(
            context = context,
            bow = bow,
            arrow = arrow,
            telemetry = telemetry,
            unitLabel = unitLabel,
            ticks = ticks,
        )
        val attrs = PrintAttributes.Builder()
            .setMediaSize(PrintAttributes.MediaSize.NA_LETTER)
            .setMinMargins(PrintAttributes.Margins.NO_MARGINS)
            .build()
        printManager.print(jobName, adapter, attrs)
    }
}

class SightTapePrintAdapter(
    private val context: Context,
    private val bow: BowInput,
    private val arrow: ArrowInput,
    private val telemetry: ArrowTelemetry,
    private val unitLabel: String,
    private val ticks: List<SightTickMark>,
) : PrintDocumentAdapter() {

    private var printAttributes: PrintAttributes? = null

    override fun onLayout(
        oldAttributes: PrintAttributes?,
        newAttributes: PrintAttributes,
        cancellationSignal: CancellationSignal?,
        callback: LayoutResultCallback,
        extras: Bundle?,
    ) {
        if (cancellationSignal?.isCanceled == true) {
            callback.onLayoutCancelled()
            return
        }
        printAttributes = newAttributes
        val info = PrintDocumentInfo.Builder("nocktune_sight_tape_1to1.pdf")
            .setContentType(PrintDocumentInfo.CONTENT_TYPE_DOCUMENT)
            .setPageCount(1)
            .build()
        callback.onLayoutFinished(info, true)
    }

    override fun onWrite(
        pages: Array<out PageRange>,
        destination: ParcelFileDescriptor,
        cancellationSignal: CancellationSignal?,
        callback: WriteResultCallback,
    ) {
        val attrs = printAttributes ?: PrintAttributes.Builder()
            .setMediaSize(PrintAttributes.MediaSize.NA_LETTER)
            .build()
        val pdfDoc = PrintedPdfDocument(context, attrs)
        try {
            val page = pdfDoc.startPage(0)
            val canvas = page.canvas

            val inkPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = Color.BLACK
                strokeWidth = 0.8f
                style = Paint.Style.STROKE
            }
            val boldTickPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = Color.BLACK
                strokeWidth = 1.25f
                style = Paint.Style.STROKE
            }
            val titlePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = Color.BLACK
                textSize = 14f
                typeface = Typeface.create(Typeface.MONOSPACE, Typeface.BOLD)
            }
            val labelPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = Color.BLACK
                textSize = 8.5f
                typeface = Typeface.create(Typeface.MONOSPACE, Typeface.NORMAL)
            }
            val accentPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = Color.rgb(63, 107, 4)
                strokeWidth = 1.5f
                style = Paint.Style.STROKE
            }

            val marginX = 36f
            var cursorY = 42f
            canvas.drawText("NockTune 1:1 Scale-Locked Sight Tape", marginX, cursorY, titlePaint)
            cursorY += 15f
            canvas.drawText(
                "${bow.name} | ${arrow.name} (${String.format(Locale.US, "%.0f", telemetry.totalGrains)}gr, " +
                    "${String.format(Locale.US, "%.1f", telemetry.focPercent)}% FOC, " +
                    "${String.format(Locale.US, "%.0f", telemetry.estSpeedFps)} fps)",
                marginX,
                cursorY,
                labelPaint,
            )

            // Physical Calibration Ruler Check: 50.0 mm & 2.00 inch
            cursorY += 18f
            canvas.drawText(
                "CALIBRATION CHECK: Print at 100% / Actual Size. Verify bars below before cutting!",
                marginX,
                cursorY,
                labelPaint,
            )
            cursorY += 10f
            val ruler50MmWidthPt = 50f * SightTapePrintLauncher.PT_PER_MM
            canvas.drawRect(marginX, cursorY, marginX + ruler50MmWidthPt, cursorY + 14f, accentPaint)
            for (mm in 0..50 step 5) {
                val tx = marginX + mm * SightTapePrintLauncher.PT_PER_MM
                val tickH = if (mm % 10 == 0) 14f else 8f
                canvas.drawLine(tx, cursorY, tx, cursorY + tickH, inkPaint)
            }
            canvas.drawText("50.0 mm", marginX + ruler50MmWidthPt + 6f, cursorY + 11f, labelPaint)

            val twoInchStartX = marginX + ruler50MmWidthPt + 72f
            val twoInchWidthPt = 2.0f * SightTapePrintLauncher.PT_PER_INCH
            canvas.drawRect(twoInchStartX, cursorY, twoInchStartX + twoInchWidthPt, cursorY + 14f, accentPaint)
            for (q in 0..8) {
                val tx = twoInchStartX + (q * 0.25f) * SightTapePrintLauncher.PT_PER_INCH
                val tickH = if (q % 4 == 0) 14f else 8f
                canvas.drawLine(tx, cursorY, tx, cursorY + tickH, inkPaint)
            }
            canvas.drawText("2.00 in", twoInchStartX + twoInchWidthPt + 6f, cursorY + 11f, labelPaint)

            // Render 3 identical 1:1 Sight Tape Strips (Main + 2 Spares)
            val stripTopY = cursorY + 34f
            val stripWidthPt = 16f * SightTapePrintLauncher.PT_PER_MM
            val stripGapPt = 28f * SightTapePrintLauncher.PT_PER_MM
            val maxDropMm = ticks.lastOrNull()?.dropFromAnchorMm ?: 75.0
            val stripHeightPt = (maxDropMm.toFloat() + 12f) * SightTapePrintLauncher.PT_PER_MM

            for (copyIndex in 0 until 3) {
                val stripX = marginX + copyIndex * (stripWidthPt + stripGapPt)
                canvas.drawRect(
                    stripX,
                    stripTopY,
                    stripX + stripWidthPt,
                    stripTopY + stripHeightPt,
                    inkPaint,
                )
                canvas.drawText("TAPE #${copyIndex + 1} ($unitLabel)", stripX, stripTopY - 5f, labelPaint)

                val zeroY = stripTopY + 6f * SightTapePrintLauncher.PT_PER_MM
                ticks.forEach { tick ->
                    val yPt = zeroY + (tick.dropFromAnchorMm.toFloat() * SightTapePrintLauncher.PT_PER_MM)
                    if (yPt <= stripTopY + stripHeightPt - 4f) {
                        val isMajor = tick.distance % 10 == 0
                        val isMid = tick.distance % 5 == 0
                        val tickLen = when {
                            isMajor -> stripWidthPt * 0.55f
                            isMid -> stripWidthPt * 0.38f
                            else -> stripWidthPt * 0.22f
                        }
                        canvas.drawLine(
                            stripX,
                            yPt,
                            stripX + tickLen,
                            yPt,
                            if (isMajor) boldTickPaint else inkPaint,
                        )
                        if (isMajor || isMid) {
                            canvas.drawText(
                                tick.distance.toString(),
                                stripX + tickLen + 3f,
                                yPt + 3f,
                                labelPaint,
                            )
                        }
                    }
                }
            }

            pdfDoc.finishPage(page)
            if (cancellationSignal?.isCanceled == true) {
                callback.onWriteCancelled()
                return
            }
            FileOutputStream(destination.fileDescriptor).use { out ->
                pdfDoc.writeTo(out)
            }
            callback.onWriteFinished(arrayOf(PageRange.ALL_PAGES))
        } catch (t: Throwable) {
            callback.onWriteFailed(t.message ?: "Failed to generate 1:1 Sight Tape PDF")
        } finally {
            pdfDoc.close()
        }
    }
}
