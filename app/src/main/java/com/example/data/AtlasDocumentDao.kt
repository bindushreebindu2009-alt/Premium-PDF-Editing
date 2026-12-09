package com.example.data

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface AtlasDocumentDao {
    @Query("SELECT * FROM atlas_documents ORDER BY updatedAt DESC")
    fun observeAllDocuments(): Flow<List<AtlasDocumentEntity>>

    @Query("SELECT * FROM atlas_documents WHERE id = :id LIMIT 1")
    suspend fun getDocumentById(id: String): AtlasDocumentEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertDocument(document: AtlasDocumentEntity)

    @Query("DELETE FROM atlas_documents WHERE id = :id")
    suspend fun deleteDocumentById(id: String)
}
