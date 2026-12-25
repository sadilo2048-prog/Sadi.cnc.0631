package app.mobilecad.ui

import android.graphics.Paint
import android.graphics.pdf.PdfDocument
import android.text.Layout
import android.text.StaticLayout
import android.text.TextPaint
import android.text.TextDirectionHeuristics
import java.io.File
import java.io.FileOutputStream

/** Writes a paginated, bidi-aware local diagnostic PDF. */
fun writeDiagnosticPdf(report: String, target: File) {
    val width = 595
    val height = 842
    val margin = 36
    val contentWidth = width - margin * 2
    val contentHeight = height - margin * 2
    val paint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
        color = android.graphics.Color.BLACK
        textSize = 9.5f
    }
    val layout = StaticLayout.Builder.obtain(report, 0, report.length, paint, contentWidth)
        .setAlignment(Layout.Alignment.ALIGN_NORMAL)
        .setTextDirection(TextDirectionHeuristics.FIRSTSTRONG_RTL)
        .setLineSpacing(2f, 1f)
        .build()
    val pages = maxOf(1, (layout.height + contentHeight - 1) / contentHeight)
    val document = PdfDocument()
    try {
        for (pageNumber in 0 until pages) {
            val page = document.startPage(PdfDocument.PageInfo.Builder(width, height, pageNumber + 1).create())
            page.canvas.save()
            page.canvas.translate(margin.toFloat(), margin.toFloat())
            page.canvas.clipRect(0f, (pageNumber * contentHeight).toFloat(), contentWidth.toFloat(), ((pageNumber + 1) * contentHeight).toFloat())
            page.canvas.translate(0f, -(pageNumber * contentHeight).toFloat())
            layout.draw(page.canvas)
            page.canvas.restore()
            document.finishPage(page)
        }
        FileOutputStream(target).use { document.writeTo(it) }
    } finally {
        document.close()
    }
}
