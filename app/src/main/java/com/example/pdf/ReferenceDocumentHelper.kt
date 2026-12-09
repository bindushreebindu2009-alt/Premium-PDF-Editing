package com.example.pdf

import android.content.Context
import android.graphics.pdf.PdfRenderer
import android.net.Uri
import android.os.ParcelFileDescriptor
import android.provider.OpenableColumns
import android.util.Log
import com.example.model.AttachmentKind
import com.example.model.ReferenceAttachment
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File
import java.util.UUID

private const val TAG = "ReferenceDocHelper"

object ReferenceDocumentHelper {

    suspend fun importFromUri(context: Context, uri: Uri): ReferenceAttachment? = withContext(Dispatchers.IO) {
        try {
            val contentResolver = context.contentResolver
            val detectedMime = contentResolver.getType(uri).orEmpty()
            var displayName = "reference_file"
            var reportedSize = 0L

            contentResolver.query(uri, null, null, null, null)?.use { cursor ->
                val nameIndex = cursor.getColumnIndex(OpenableColumns.DISPLAY_NAME)
                val sizeIndex = cursor.getColumnIndex(OpenableColumns.SIZE)
                if (cursor.moveToFirst()) {
                    if (nameIndex >= 0) {
                        displayName = cursor.getString(nameIndex) ?: displayName
                    }
                    if (sizeIndex >= 0) {
                        reportedSize = cursor.getLong(sizeIndex)
                    }
                }
            }

            val lowerName = displayName.lowercase()
            val kind = when {
                detectedMime == "application/pdf" || lowerName.endsWith(".pdf") -> AttachmentKind.PDF
                detectedMime.startsWith("image/") ||
                    lowerName.endsWith(".png") ||
                    lowerName.endsWith(".jpg") ||
                    lowerName.endsWith(".jpeg") ||
                    lowerName.endsWith(".webp") -> AttachmentKind.IMAGE
                else -> AttachmentKind.TEXT
            }

            val finalMime = when {
                detectedMime.isNotBlank() -> detectedMime
                kind == AttachmentKind.PDF -> "application/pdf"
                kind == AttachmentKind.IMAGE -> "image/jpeg"
                else -> "text/plain"
            }

            val refDir = File(context.cacheDir, "ref_docs").apply { mkdirs() }
            val id = UUID.randomUUID().toString().take(8)
            val safeFileName = "${id}_${displayName.replace(Regex("[^a-zA-Z0-9._-]"), "_")}"
            val localCopy = File(refDir, safeFileName)

            contentResolver.openInputStream(uri)?.use { input ->
                localCopy.outputStream().use { output ->
                    input.copyTo(output)
                }
            } ?: return@withContext null

            val actualSize = if (localCopy.length() > 0) localCopy.length() else reportedSize
            var pageCount: Int? = null
            if (kind == AttachmentKind.PDF) {
                pageCount = inspectPdfPageCount(localCopy)
            }

            ReferenceAttachment(
                id = id,
                uriString = Uri.fromFile(localCopy).toString(),
                displayName = displayName,
                mimeType = finalMime,
                sizeBytes = actualSize,
                kind = kind,
                pageCount = pageCount
            )
        } catch (e: Exception) {
            Log.e(TAG, "Failed to import reference document", e)
            null
        }
    }

    private fun inspectPdfPageCount(file: File): Int? {
        return try {
            ParcelFileDescriptor.open(file, ParcelFileDescriptor.MODE_READ_ONLY).use { pfd ->
                PdfRenderer(pfd).use { renderer ->
                    renderer.pageCount
                }
            }
        } catch (e: Exception) {
            Log.w(TAG, "Could not read PDF page count", e)
            null
        }
    }

    fun formatBytes(bytes: Long): String {
        return when {
            bytes >= 1024 * 1024 -> String.format("%.1f MB", bytes / (1024f * 1024f))
            bytes >= 1024 -> "${bytes / 1024} KB"
            else -> "$bytes B"
        }
    }
}
