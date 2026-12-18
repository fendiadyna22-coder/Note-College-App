package com.notecollege.app.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.notecollege.app.data.model.Folder
import com.notecollege.app.data.model.Note
import com.notecollege.app.data.repository.FolderRepository
import com.notecollege.app.data.repository.NoteRepository
import com.notecollege.app.notification.AlarmScheduler
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import javax.inject.Inject

// ─── UI State ─────────────────────────────────────────────────────────────────

enum class SortOrder { NEWEST, OLDEST, ALPHABETICAL }

data class HomeUiState(
    val notes:          List<Note>   = emptyList(),
    val folders:        List<Folder> = emptyList(),
    val isLoading:      Boolean      = true,
    val selectedFolder: Long?        = null,
    val searchQuery:    String       = "",
    val sortOrder:      SortOrder    = SortOrder.NEWEST,
)

// ─── ViewModel ────────────────────────────────────────────────────────────────

@OptIn(ExperimentalCoroutinesApi::class)
@HiltViewModel
class NoteViewModel @Inject constructor(
    private val noteRepo:   NoteRepository,
    private val folderRepo: FolderRepository,
    private val scheduler:  AlarmScheduler,          // ← injeksi scheduler
) : ViewModel() {

    private val _searchQuery    = MutableStateFlow("")
    private val _selectedFolder = MutableStateFlow<Long?>(null)
    private val _sortOrder      = MutableStateFlow(SortOrder.NEWEST)

    val uiState: StateFlow<HomeUiState> = combine(
        _searchQuery.flatMapLatest { q ->
            if (q.isBlank()) noteRepo.getAllNotes()
            else noteRepo.searchNotes(q)
        },
        folderRepo.getAllFolders(),
        _selectedFolder,
        _searchQuery,
        _sortOrder,
    ) { notes, folders, selectedFolder, query, sort ->

        val filtered = if (selectedFolder != null)
            notes.filter { it.folderId == selectedFolder }
        else notes

        val sorted = when (sort) {
            SortOrder.NEWEST       -> filtered.sortedByDescending { it.updatedAt }
            SortOrder.OLDEST       -> filtered.sortedBy { it.updatedAt }
            SortOrder.ALPHABETICAL -> filtered.sortedBy { it.title }
        }

        HomeUiState(
            notes          = sorted.sortedByDescending { it.isPinned },
            folders        = folders,
            isLoading      = false,
            selectedFolder = selectedFolder,
            searchQuery    = query,
            sortOrder      = sort,
        )
    }.stateIn(
        scope        = viewModelScope,
        started      = SharingStarted.WhileSubscribed(5_000),
        initialValue = HomeUiState(),
    )

    // ── Aksi UI ───────────────────────────────────────────────────────────────

    fun setSearchQuery(q: String)      { _searchQuery.value = q }
    fun setSelectedFolder(id: Long?)   { _selectedFolder.value = id }
    fun setSortOrder(order: SortOrder) { _sortOrder.value = order }

    /**
     * Simpan catatan + jadwalkan alarm jika ada deadline.
     * Alarm lama dibatalkan dulu agar tidak duplikat saat edit.
     */
    fun saveNote(note: Note) = viewModelScope.launch {
        // Batalkan alarm lama jika ini adalah edit (id != 0)
        if (note.id != 0L) scheduler.cancel(note.id)

        val savedId = noteRepo.saveNote(note)

        // Jadwalkan alarm baru jika ada deadline
        if (note.deadline != null) {
            val saved = noteRepo.getNoteById(savedId) ?: note.copy(id = savedId)
            scheduler.schedule(saved)
        }
    }

    /**
     * Hapus catatan + batalkan semua alarmnya.
     */
    fun deleteNote(note: Note) = viewModelScope.launch {
        scheduler.cancel(note.id)
        noteRepo.deleteNote(note)
    }

    fun togglePin(note: Note) = viewModelScope.launch {
        noteRepo.saveNote(note.copy(isPinned = !note.isPinned))
    }

    fun saveFolder(folder: Folder) = viewModelScope.launch { folderRepo.saveFolder(folder) }
    fun deleteFolder(folder: Folder) = viewModelScope.launch { folderRepo.deleteFolder(folder) }

    suspend fun getNoteById(id: Long): Note? = noteRepo.getNoteById(id)
}
