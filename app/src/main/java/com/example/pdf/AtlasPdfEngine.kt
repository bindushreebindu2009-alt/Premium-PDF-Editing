package com.example.pdf

import android.content.Context
import android.content.Intent
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.Typeface
import android.graphics.pdf.PdfDocument
import android.graphics.pdf.PdfRenderer
import android.net.Uri
import android.os.ParcelFileDescriptor
import android.print.PrintAttributes
import android.print.PrintManager
import android.util.Log
import android.webkit.WebView
import androidx.core.content.FileProvider
import com.example.model.ThemeVariant
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlinx.coroutines.withContext
import org.json.JSONObject
import java.io.File
import java.io.FileOutputStream
import kotlin.coroutines.resume
import kotlin.math.ceil

private const val TAG = "AtlasPdfEngine"

// ISO A4 in PostScript points (72 dpi)
private const val A4_WIDTH_PT = 595
private const val A4_HEIGHT_PT = 842
private const val MARGIN_TOP_PT = 45f
private const val MARGIN_SIDE_PT = 38f
private const val MARGIN_BOTTOM_PT = 48f
private const val CONTENT_WIDTH_PT = A4_WIDTH_PT - (MARGIN_SIDE_PT * 2f)
private const val CONTENT_HEIGHT_PT = A4_HEIGHT_PT - MARGIN_TOP_PT - MARGIN_BOTTOM_PT

data class PdfRenderResult(
    val pdfFile: File,
    val pageCount: Int,
    val fileSizeBytes: Long
)

object AtlasPdfEngine {

    /**
     * Directly renders the loaded Atlas V2 HTML+SVG WebView into a real multi-page A4 PDF file
     * with solid dark #0B0D12 (or light) full-bleed page backgrounds, running header,
     * bottom-centre page numbers, and smart JS pagination so diagrams and tables never split.
     */
    suspend fun renderWebViewToA4Pdf(
        webView: WebView,
        outputFile: File,
        subjectHeader: String,
        themeVariant: ThemeVariant
    ): PdfRenderResult = withContext(Dispatchers.Main) {
        val viewWidthPx = webView.width.coerceAtLeast(360)
        val scaleToPdf = CONTENT_WIDTH_PT / viewWidthPx.toFloat()
        val pageSliceHeightPx = CONTENT_HEIGHT_PT / scaleToPdf

        // Run JS smart-paginator to align chapters, figures, tables, and boxes cleanly to A4 pages
        val jsResult = evaluateJsSuspend(
            webView,
            "(function(){ return window.__atlasPreparePagination ? window.__atlasPreparePagination(${pageSliceHeightPx.toInt()}) : '{\"pageCount\":1,\"totalHeight\":1000}'; })()"
        )
        // Allow Chromium layout engine a brief frame to commit spacer heights
        delay(220L)

        var jsTotalHeightCss = 0f
        var jsPageCount = 1
        try {
            val cleaned = jsResult
                .trim()
                .removeSurrounding("\"")
                .replace("\\\"", "\"")
            val json = JSONObject(cleaned)
            jsTotalHeightCss = json.optDouble("totalHeight", 0.0).toFloat()
            jsPageCount = json.optInt("pageCount", 1).coerceAtLeast(1)
        } catch (e: Exception) {
            Log.w(TAG, "Pagination JSON parse fallback: $jsResult", e)
        }

        val densityScale = webView.scale.takeIf { it > 0f } ?: webView.resources.displayMetrics.density
        val measuredFullHeightPx = maxOf(
            webView.contentHeight * densityScale,
            jsTotalHeightCss * densityScale,
            pageSliceHeightPx
        )
        val totalPages = maxOf(
            jsPageCount,
            ceil(measuredFullHeightPx / pageSliceHeightPx).toInt()
        ).coerceIn(1, 40)

        val bgColor = if (themeVariant == ThemeVariant.DARK_BLUE_PRO) {
            Color.parseColor("#0B0D12")
        } else {
            Color.WHITE
        }
        val headerColor = if (themeVariant == ThemeVariant.DARK_BLUE_PRO) {
            Color.parseColor("#5A6478")
        } else {
            Color.parseColor("#64748B")
        }
        val pageNumColor = if (themeVariant == ThemeVariant.DARK_BLUE_PRO) {
            Color.parseColor("#6B8CFF")
        } else {
            Color.parseColor("#1D4ED8")
        }

        val headerPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = headerColor
            textSize = 8f
            textAlign = Paint.Align.RIGHT
            typeface = Typeface.SANS_SERIF
        }
        val pageNumPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = pageNumColor
            textSize = 9f
            textAlign = Paint.Align.CENTER
            typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD)
        }

        val prevScrollX = webView.scrollX
        val prevScrollY = webView.scrollY
        val pdfDocument = PdfDocument()

        try {
            for (pageIndex in 0 until totalPages) {
                val pageInfo = PdfDocument.PageInfo.Builder(A4_WIDTH_PT, A4_HEIGHT_PT, pageIndex + 1).create()
                val page = pdfDocument.startPage(pageInfo)
                val canvas: Canvas = page.canvas

                // 1. Full-bleed page background (zero white gaps on dark theme!)
                canvas.drawColor(bgColor)

                // 2. Render exact page slice from WebView into A4 content frame
                val sliceTopPx = pageIndex * pageSliceHeightPx
                canvas.save()
                canvas.clipRect(
                    MARGIN_SIDE_PT,
                    MARGIN_TOP_PT,
                    A4_WIDTH_PT - MARGIN_SIDE_PT,
                    A4_HEIGHT_PT - MARGIN_BOTTOM_PT
                )
                canvas.translate(MARGIN_SIDE_PT, MARGIN_TOP_PT)
                canvas.scale(scaleToPdf, scaleToPdf)
                canvas.translate(0f, -sliceTopPx)
                webView.scrollTo(0, 0)
                webView.draw(canvas)
                canvas.restore()

                // 3. Running header (top-right) and page number (bottom-centre) on pages 2+
                if (pageIndex > 0) {
                    canvas.drawText(
                        subjectHeader,
                        A4_WIDTH_PT - MARGIN_SIDE_PT,
                        27f,
                        headerPaint
                    )
                    canvas.drawText(
                        "${pageIndex + 1}",
                        A4_WIDTH_PT / 2f,
                        A4_HEIGHT_PT - 20f,
                        pageNumPaint
                    )
                }

                pdfDocument.finishPage(page)
            }

            webView.scrollTo(prevScrollX, prevScrollY)

            withContext(Dispatchers.IO) {
                outputFile.parentFile?.mkdirs()
                FileOutputStream(outputFile).use { fos ->
                    pdfDocument.writeTo(fos)
                }
            }

            PdfRenderResult(
                pdfFile = outputFile,
                pageCount = totalPages,
                fileSizeBytes = outputFile.length()
            )
        } finally {
            pdfDocument.close()
        }
    }

    /**
     * Launches Android's native Chromium Print-to-PDF service pre-configured to ISO A4,
     * zero margins, and full color graphics for selectable-text vector PDF output.
     */
    fun launchSystemPrintPdf(context: Context, webView: WebView, jobName: String) {
        val printManager = context.getSystemService(Context.PRINT_SERVICE) as? PrintManager ?: return
        val adapter = webView.createPrintDocumentAdapter(jobName)
        val attributes = PrintAttributes.Builder()
            .setMediaSize(PrintAttributes.MediaSize.ISO_A4)
            .setResolution(PrintAttributes.Resolution("atlas_pdf", "Atlas High-Res", 300, 300))
            .setMinMargins(PrintAttributes.Margins.NO_MARGINS)
            .setColorMode(PrintAttributes.COLOR_MODE_COLOR)
            .build()
        printManager.print(jobName, adapter, attributes)
    }

    /**
     * Renders every page of a generated PDF file into crisp Bitmaps using Android's native
     * PdfRenderer for the in-app Visual QA Page Inspector (Atlas V2 Step 7).
     */
    suspend fun rasterizePdfForVisualQa(
        pdfFile: File,
        targetWidthPx: Int = 920
    ): List<Bitmap> = withContext(Dispatchers.IO) {
        if (!pdfFile.exists()) return@withContext emptyList()
        val bitmaps = mutableListOf<Bitmap>()
        try {
            ParcelFileDescriptor.open(pdfFile, ParcelFileDescriptor.MODE_READ_ONLY).use { pfd ->
                PdfRenderer(pfd).use { renderer ->
                    val count = renderer.pageCount.coerceAtMost(30)
                    for (i in 0 until count) {
                        renderer.openPage(i).use { page ->
                            val aspect = page.height.toFloat() / page.width.coerceAtLeast(1).toFloat()
                            val width = targetWidthPx
                            val height = (width * aspect).toInt().coerceAtLeast(100)
                            val bmp = Bitmap.createBitmap(width, height, Bitmap.Config.ARGB_8888)
                            bmp.eraseColor(Color.parseColor("#0B0D12"))
                            page.render(bmp, null, null, PdfRenderer.Page.RENDER_MODE_FOR_DISPLAY)
                            bitmaps.add(bmp)
                        }
                    }
                }
            }
        } catch (e: Exception) {
            Log.e(TAG, "PdfRenderer QA rasterization failed", e)
        }
        bitmaps
    }

    suspend fun copyFileToUri(context: Context, sourceFile: File, destinationUri: Uri): Boolean =
        withContext(Dispatchers.IO) {
            try {
                context.contentResolver.openOutputStream(destinationUri)?.use { out ->
                    sourceFile.inputStream().use { input ->
                        input.copyTo(out)
                    }
                } ?: return@withContext false
                true
            } catch (e: Exception) {
                Log.e(TAG, "Failed to export file to URI", e)
                false
            }
        }

    fun shareFile(context: Context, file: File, mimeType: String, title: String) {
        val uri = FileProvider.getUriForFile(
            context,
            "${context.packageName}.fileprovider",
            file
        )
        val shareIntent = Intent(Intent.ACTION_SEND).apply {
            type = mimeType
            putExtra(Intent.EXTRA_STREAM, uri)
            putExtra(Intent.EXTRA_SUBJECT, title)
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
        }
        context.startActivity(Intent.createChooser(shareIntent, title))
    }

    private suspend fun evaluateJsSuspend(webView: WebView, script: String): String =
        suspendCancellableCoroutine { cont ->
            webView.evaluateJavascript(script) { value ->
                if (cont.isActive) {
                    cont.resume(value ?: "")
                }
            }
        }
}
