package com.example.data

import android.content.Context
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.withContext
import java.io.File

class AtlasDocumentRepository(
    private val context: Context,
    private val dao: AtlasDocumentDao
) {
    val allDocuments: Flow<List<AtlasDocumentEntity>> = dao.observeAllDocuments()

    private val htmlDir: File
        get() = File(context.filesDir, "atlas_html").apply { mkdirs() }

    private val pdfDir: File
        get() = File(context.filesDir, "atlas_pdfs").apply { mkdirs() }

    suspend fun saveHtmlFile(documentId: String, fullHtml: String): File = withContext(Dispatchers.IO) {
        val file = File(htmlDir, "atlas_$documentId.html")
        file.writeText(fullHtml, Charsets.UTF_8)
        file
    }

    fun targetPdfFile(documentId: String): File {
        return File(pdfDir, "atlas_$documentId.pdf")
    }

    suspend fun readHtmlFile(path: String): String? = withContext(Dispatchers.IO) {
        val file = File(path)
        if (file.exists()) file.readText(Charsets.UTF_8) else null
    }

    suspend fun upsert(entity: AtlasDocumentEntity) {
        dao.upsertDocument(entity)
    }

    suspend fun getById(id: String): AtlasDocumentEntity? = dao.getDocumentById(id)

    suspend fun deleteDocument(entity: AtlasDocumentEntity) = withContext(Dispatchers.IO) {
        File(entity.htmlFilePath).delete()
        entity.pdfFilePath?.let { File(it).delete() }
        dao.deleteDocumentById(entity.id)
    }
}
