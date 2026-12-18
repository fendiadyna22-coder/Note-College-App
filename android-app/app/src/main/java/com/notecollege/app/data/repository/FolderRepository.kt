package com.notecollege.app.data.repository

import com.notecollege.app.data.db.FolderDao
import com.notecollege.app.data.model.Folder
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class FolderRepository @Inject constructor(
    private val dao: FolderDao,
) {
    fun getAllFolders(): Flow<List<Folder>>     = dao.getAllFolders()
    suspend fun getFolderById(id: Long): Folder? = dao.getFolderById(id)
    suspend fun saveFolder(folder: Folder): Long {
        return if (folder.id == 0L) dao.insertFolder(folder)
        else { dao.updateFolder(folder); folder.id }
    }
    suspend fun deleteFolder(folder: Folder)   = dao.deleteFolder(folder)
}
