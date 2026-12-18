package com.notecollege.app.data.db

import androidx.room.Database
import androidx.room.RoomDatabase
import androidx.room.TypeConverters
import com.notecollege.app.data.model.Folder
import com.notecollege.app.data.model.Note

/**
 * Room database — satu-satunya instance per proses (singleton via Hilt).
 */
@Database(
    entities  = [Note::class, Folder::class],
    version   = 1,
    exportSchema = true,
)
@TypeConverters(Converters::class)
abstract class NoteDatabase : RoomDatabase() {
    abstract fun noteDao():   NoteDao
    abstract fun folderDao(): FolderDao
}
