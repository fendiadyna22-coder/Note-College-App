package com.notecollege.app.data.db

import androidx.room.*
import com.notecollege.app.data.model.Note
import kotlinx.coroutines.flow.Flow

/**
 * DAO untuk operasi CRUD catatan.
 * Semua query yang mengembalikan list menggunakan Flow agar UI reaktif.
 */
@Dao
interface NoteDao {

    // ── Queries ──────────────────────────────────────────────────────────────

    @Query("""
        SELECT * FROM notes
        ORDER BY isPinned DESC, updatedAt DESC
    """)
    fun getAllNotes(): Flow<List<Note>>

    @Query("""
        SELECT * FROM notes
        WHERE folderId = :folderId
        ORDER BY isPinned DESC, updatedAt DESC
    """)
    fun getNotesByFolder(folderId: Long): Flow<List<Note>>

    @Query("""
        SELECT * FROM notes
        WHERE LOWER(title)   LIKE '%' || LOWER(:query) || '%'
           OR LOWER(content) LIKE '%' || LOWER(:query) || '%'
        ORDER BY updatedAt DESC
    """)
    fun searchNotes(query: String): Flow<List<Note>>

    @Query("SELECT * FROM notes WHERE id = :id")
    suspend fun getNoteById(id: Long): Note?

    // ── Mutations ─────────────────────────────────────────────────────────────

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertNote(note: Note): Long

    @Update
    suspend fun updateNote(note: Note)

    @Delete
    suspend fun deleteNote(note: Note)

    @Query("DELETE FROM notes WHERE id = :id")
    suspend fun deleteNoteById(id: Long)
}
