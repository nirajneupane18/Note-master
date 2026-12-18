package com.example.engine

import android.content.Context
import android.content.Intent
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.Typeface
import android.graphics.pdf.PdfDocument
import android.net.Uri
import android.text.Layout
import android.text.StaticLayout
import android.text.TextPaint
import androidx.core.content.FileProvider
import com.example.data.model.ExportFormat
import com.example.data.model.HighlightKind
import com.example.data.model.NoteEntity
import com.example.data.model.PaperStyle
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File
import java.io.FileOutputStream

object ExportEngine {

    suspend fun exportToTempFile(
        context: Context,
        notes: List<NoteEntity>,
        format: ExportFormat,
        paperStyle: PaperStyle
    ): File = withContext(Dispatchers.IO) {
        val dir = File(context.cacheDir, "exports").apply { mkdirs() }
        val baseName = if (notes.size == 1) {
            notes.first().title.replace(Regex("[^A-Za-z0-9_-]"), "_").take(32).ifBlank { "NoteMaster" }
        } else {
            "NoteMaster_Book_${notes.size}_Notes"
        }
        val file = File(dir, "$baseName.${format.ext}")

        when (format) {
            ExportFormat.TXT -> file.writeText(buildPlainText(notes))
            ExportFormat.MD -> file.writeText(buildMarkdown(notes))
            ExportFormat.HTML -> file.writeText(buildHtml(notes, paperStyle))
            ExportFormat.PDF -> writePdf(file, notes, paperStyle)
            ExportFormat.PNG -> writePngSnapshot(file, notes, paperStyle)
        }
        file
    }

    suspend fun writeToUri(
        context: Context,
        targetUri: Uri,
        notes: List<NoteEntity>,
        format: ExportFormat,
        paperStyle: PaperStyle
    ) = withContext(Dispatchers.IO) {
        val temp = exportToTempFile(context, notes, format, paperStyle)
        context.contentResolver.openOutputStream(targetUri)?.use { out ->
            temp.inputStream().use { input -> input.copyTo(out) }
        }
    }

    fun shareFile(context: Context, file: File, format: ExportFormat) {
        val uri = FileProvider.getUriForFile(
            context,
            "${context.packageName}.fileprovider",
            file
        )
        val intent = Intent(Intent.ACTION_SEND).apply {
            type = format.mimeType
            putExtra(Intent.EXTRA_STREAM, uri)
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
        }
        val chooser = Intent.createChooser(intent, "Share ${format.label}").apply {
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        context.startActivity(chooser)
    }

    private fun buildPlainText(notes: List<NoteEntity>): String = buildString {
        notes.forEachIndexed { idx, note ->
            if (idx > 0) appendLine("\n========================================\n")
            appendLine(note.title)
            appendLine("Subject: ${note.subject} | Source: ${note.sourceType}")
            appendLine("----------------------------------------")
            appendLine(note.content)
            if (note.summary.isNotBlank()) {
                appendLine("\n[AI Summary]\n${note.summary}")
            }
        }
    }

    private fun buildMarkdown(notes: List<NoteEntity>): String = buildString {
        notes.forEachIndexed { idx, note ->
            if (idx > 0) appendLine("\n---\n")
            appendLine("# ${note.title}")
            appendLine("*Subject:* **${note.subject}**")
            appendLine()
            note.content.lines().forEach { line ->
                val segs = NlpStudyEngine.autoHighlightLine(line)
                if (segs.any { it.kind == HighlightKind.FORMULA }) {
                    appendLine("`$line`")
                } else {
                    appendLine(line)
                }
            }
            if (note.summary.isNotBlank()) {
                appendLine("\n> **Summary:** ${note.summary}")
            }
        }
    }

    private fun buildHtml(notes: List<NoteEntity>, paperStyle: PaperStyle): String {
        val bgCss = if (paperStyle == PaperStyle.RULED_LINED) {
            "background-image: repeating-linear-gradient(transparent, transparent 27px, #93c5fd 28px); border-left: 3px solid #ef4444; padding-left: 24px;"
        } else {
            "background: #fdfcf7;"
        }
        return buildString {
            appendLine("<!DOCTYPE html><html><head><meta charset='UTF-8'>")
            appendLine("<style>body{font-family:Georgia,serif;background:#e2e8f0;padding:24px;} .page{max-width:760px;margin:20px auto;padding:36px;box-shadow:0 8px 30px rgba(0,0,0,0.12);$bgCss line-height:28px;color:#181c2e;} .def{background:#fef08a;} .formula{background:#cffafe;font-family:monospace;padding:2px 6px;border-radius:4px;} .law{background:#d1fae5;} .date{background:#f3e8ff;}</style>")
            appendLine("</head><body>")
            notes.forEach { note ->
                appendLine("<div class='page'><h1>${escapeHtml(note.title)}</h1><p><em>${escapeHtml(note.subject)}</em></p>")
                note.content.lines().forEach { line ->
                    append("<p>")
                    NlpStudyEngine.autoHighlightLine(line).forEach { seg ->
                        val cls = when (seg.kind) {
                            HighlightKind.DEFINITION -> "def"
                            HighlightKind.FORMULA -> "formula"
                            HighlightKind.FACT_LAW -> "law"
                            HighlightKind.DATE_FIGURE -> "date"
                            HighlightKind.NORMAL -> ""
                        }
                        if (cls.isEmpty()) append(escapeHtml(seg.text))
                        else append("<span class='$cls'>${escapeHtml(seg.text)}</span>")
                    }
                    appendLine("</p>")
                }
                appendLine("</div>")
            }
            appendLine("</body></html>")
        }
    }

    private fun escapeHtml(s: String): String =
        s.replace("&", "&amp;").replace("<", "&lt;").replace(">", "&gt;")

    private fun writePdf(file: File, notes: List<NoteEntity>, paperStyle: PaperStyle) {
        val pdf = PdfDocument()
        val pageWidth = 595
        val pageHeight = 842
        val margin = 48

        val titlePaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor("#181C2E")
            textSize = 18f
            typeface = Typeface.create(Typeface.SERIF, Typeface.BOLD)
        }
        val bodyPaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor("#1E293B")
            textSize = 12.5f
            typeface = Typeface.create(Typeface.SERIF, Typeface.NORMAL)
        }

        var pageNum = 1
        notes.forEach { note ->
            val text = "${note.title}\n[${note.subject}]\n\n${note.content}" +
                if (note.summary.isNotBlank()) "\n\nSummary:\n${note.summary}" else ""
            val layout = StaticLayout.Builder.obtain(
                text, 0, text.length, bodyPaint, pageWidth - margin * 2
            ).setLineSpacing(6f, 1.15f).build()

            var currentLine = 0
            while (currentLine < layout.lineCount) {
                val pageInfo = PdfDocument.PageInfo.Builder(pageWidth, pageHeight, pageNum++).create()
                val page = pdf.startPage(pageInfo)
                drawPaperBackground(page.canvas, pageWidth, pageHeight, paperStyle)

                val canvas = page.canvas
                canvas.drawText("Note Master • ${note.subject}", margin.toFloat(), 32f, titlePaint.apply { textSize = 11f })
                var y = 64f
                while (currentLine < layout.lineCount && y < pageHeight - margin) {
                    val start = layout.getLineStart(currentLine)
                    val end = layout.getLineEnd(currentLine)
                    val lineStr = text.substring(start, end).trimEnd('\n')
                    canvas.drawText(lineStr, margin.toFloat(), y, bodyPaint)
                    y += 22f
                    currentLine++
                }
                pdf.finishPage(page)
            }
        }
        FileOutputStream(file).use { pdf.writeTo(it) }
        pdf.close()
    }

    private fun writePngSnapshot(file: File, notes: List<NoteEntity>, paperStyle: PaperStyle) {
        val width = 1080
        val height = 1520
        val bmp = Bitmap.createBitmap(width, height, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(bmp)
        drawPaperBackground(canvas, width, height, paperStyle)

        val titlePaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor("#0B0F29")
            textSize = 42f
            typeface = Typeface.create(Typeface.SERIF, Typeface.BOLD)
        }
        val bodyPaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor("#1E293B")
            textSize = 27f
            typeface = Typeface.create(Typeface.SERIF, Typeface.NORMAL)
        }

        val first = notes.firstOrNull()
        val header = if (notes.size == 1 && first != null) first.title else "Note Master Study Book (${notes.size} Notes)"
        canvas.drawText(header.take(40), 92f, 110f, titlePaint)

        val combined = buildPlainText(notes).take(2600)
        val staticLayout = StaticLayout.Builder.obtain(
            combined, 0, combined.length, bodyPaint, width - 160
        ).setLineSpacing(10f, 1.2f).build()

        canvas.save()
        canvas.translate(92f, 165f)
        staticLayout.draw(canvas)
        canvas.restore()

        FileOutputStream(file).use { bmp.compress(Bitmap.CompressFormat.PNG, 95, it) }
        bmp.recycle()
    }

    private fun drawPaperBackground(canvas: Canvas, width: Int, height: Int, style: PaperStyle) {
        canvas.drawColor(Color.parseColor("#FDFCF7"))
        if (style == PaperStyle.RULED_LINED) {
            val linePaint = Paint().apply {
                color = Color.parseColor("#93C5FD")
                strokeWidth = 1.5f
            }
            var y = 60f
            while (y < height - 30) {
                canvas.drawLine(0f, y, width.toFloat(), y, linePaint)
                y += 28f
            }
            val marginPaint = Paint().apply {
                color = Color.parseColor("#EF4444")
                strokeWidth = 2.5f
            }
            val marginX = (width * 0.11f)
            canvas.drawLine(marginX, 0f, marginX, height.toFloat(), marginPaint)
        }
    }
}
