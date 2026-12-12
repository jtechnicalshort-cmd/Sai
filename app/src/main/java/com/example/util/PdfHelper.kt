package com.example.util

import android.content.Context
import android.graphics.Color
import android.graphics.Paint
import android.graphics.Typeface
import android.graphics.pdf.PdfDocument
import android.net.Uri
import android.provider.OpenableColumns
import com.example.data.local.entity.StudyNoteEntity
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

object PdfHelper {

    fun getFileName(context: Context, uri: Uri): String {
        var name = "Uploaded_Document.pdf"
        context.contentResolver.query(uri, null, null, null, null)?.use { cursor ->
            val idx = cursor.getColumnIndex(OpenableColumns.DISPLAY_NAME)
            if (idx >= 0 && cursor.moveToFirst()) {
                cursor.getString(idx)?.let { name = it }
            }
        }
        return name
    }

    suspend fun exportNoteAsPdf(
        context: Context,
        destinationUri: Uri,
        note: StudyNoteEntity
    ): Result<Unit> = withContext(Dispatchers.IO) {
        try {
            // If the note has an attached user PDF URI, copy it directly when readable;
            // otherwise render a clean formatted PDF using Android PdfDocument.
            val sourceUriString = note.pdfUri
            if (!sourceUriString.isNullOrBlank()) {
                val sourceUri = Uri.parse(sourceUriString)
                val copied = try {
                    context.contentResolver.openInputStream(sourceUri)?.use { input ->
                        context.contentResolver.openOutputStream(destinationUri)?.use { output ->
                            input.copyTo(output)
                            true
                        }
                    } ?: false
                } catch (_: Exception) {
                    false
                }
                if (copied) return@withContext Result.success(Unit)
            }

            val pdf = PdfDocument()
            val pageInfo = PdfDocument.PageInfo.Builder(595, 842, 1).create()
            val page = pdf.startPage(pageInfo)
            val canvas = page.canvas

            val headerPaint = Paint().apply {
                color = Color.rgb(37, 99, 235)
                style = Paint.Style.FILL
            }
            canvas.drawRect(0f, 0f, 595f, 88f, headerPaint)

            val brandPaint = Paint().apply {
                color = Color.WHITE
                textSize = 20f
                typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
                isAntiAlias = true
            }
            canvas.drawText("SAKSHAR AI — Study Note", 32f, 40f, brandPaint)

            val metaPaint = Paint().apply {
                color = Color.rgb(219, 234, 254)
                textSize = 12f
                isAntiAlias = true
            }
            canvas.drawText("${note.classLevel}  •  ${note.subject}", 32f, 66f, metaPaint)

            val titlePaint = Paint().apply {
                color = Color.rgb(15, 23, 42)
                textSize = 18f
                typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
                isAntiAlias = true
            }
            var y = 124f
            y = drawWrappedText(canvas, note.title, 32f, y, 530f, titlePaint, 24f)
            y += 6f

            val subtitlePaint = Paint().apply {
                color = Color.rgb(109, 40, 217)
                textSize = 14f
                typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
                isAntiAlias = true
            }
            y = drawWrappedText(canvas, note.titleHi, 32f, y, 530f, subtitlePaint, 20f)
            y += 14f

            val bodyPaint = Paint().apply {
                color = Color.rgb(30, 41, 59)
                textSize = 12.5f
                isAntiAlias = true
            }
            y = drawWrappedText(canvas, "Summary: ${note.summary}", 32f, y, 530f, bodyPaint, 18f)
            y += 14f
            y = drawWrappedText(canvas, "English Notes:\n${note.content}", 32f, y, 530f, bodyPaint, 18f)
            y += 14f
            drawWrappedText(canvas, "हिंदी नोट्स:\n${note.contentHi}", 32f, y, 530f, bodyPaint, 18f)

            val footerPaint = Paint().apply {
                color = Color.rgb(100, 116, 139)
                textSize = 10f
                isAntiAlias = true
            }
            canvas.drawText("SAKSHAR AI • Learn Anything, Anytime • Creator: Sakshar Jaiswal", 32f, 814f, footerPaint)

            pdf.finishPage(page)
            context.contentResolver.openOutputStream(destinationUri)?.use { out ->
                pdf.writeTo(out)
            } ?: error("Unable to open destination file")
            pdf.close()
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    private fun drawWrappedText(
        canvas: android.graphics.Canvas,
        text: String,
        x: Float,
        startY: Float,
        maxWidth: Float,
        paint: Paint,
        lineHeight: Float
    ): Float {
        var y = startY
        for (paragraph in text.split("\n")) {
            val words = paragraph.split(" ")
            var line = ""
            for (word in words) {
                val testLine = if (line.isEmpty()) word else "$line $word"
                if (paint.measureText(testLine) > maxWidth && line.isNotEmpty()) {
                    if (y < 790f) canvas.drawText(line, x, y, paint)
                    y += lineHeight
                    line = word
                } else {
                    line = testLine
                }
            }
            if (line.isNotEmpty()) {
                if (y < 790f) canvas.drawText(line, x, y, paint)
                y += lineHeight
            }
        }
        return y
    }
}
