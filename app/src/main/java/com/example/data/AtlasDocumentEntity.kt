package com.example.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "atlas_documents")
data class AtlasDocumentEntity(
    @PrimaryKey val id: String,
    val title: String,
    val subtitle: String,
    val subjectKey: String,
    val examLevel: String,
    val topicPrompt: String,
    val themeVariantKey: String,
    val bodyFragmentHtml: String,
    val htmlFilePath: String,
    val pdfFilePath: String?,
    val pageCount: Int,
    val svgCount: Int,
    val tableCount: Int,
    val boxCount: Int,
    val referenceNamesCsv: String,
    val createdAt: Long = System.currentTimeMillis(),
    val updatedAt: Long = System.currentTimeMillis()
)
