package com.notecollege.app.data.repository

import com.notecollege.app.data.db.NoteDao
import com.notecollege.app.data.model.Note
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject
import javax.inject.Singleton

/**
 * Repository catatan — satu-satunya sumber data untuk ViewModel.
 * ViewModel tidak boleh menyentuh DAO secara langsung.
 */
@Singleton
class NoteRepository @Inject constructor(
    private val dao: NoteDao,
) {
    fun getAllNotes(): Flow<List<Note>>             = dao.getAllNotes()
    fun getNotesByFolder(id: Long): Flow<List<Note>> = dao.getNotesByFolder(id)
    fun searchNotes(q: String): Flow<List<Note>>   = dao.searchNotes(q)
    suspend fun getNoteById(id: Long): Note?        = dao.getNoteById(id)
    suspend fun saveNote(note: Note): Long {
        return if (note.id == 0L) dao.insertNote(note)
        else { dao.updateNote(note.copy(updatedAt = System.currentTimeMillis())); note.id }
    }
    suspend fun deleteNote(note: Note)              = dao.deleteNote(note)
    suspend fun deleteNoteById(id: Long)            = dao.deleteNoteById(id)
}
