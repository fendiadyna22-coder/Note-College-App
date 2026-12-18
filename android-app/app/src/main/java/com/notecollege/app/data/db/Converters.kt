package com.notecollege.app.data.db

import androidx.room.TypeConverter
import com.notecollege.app.data.model.NoteColor

/**
 * Room TypeConverters — konversi enum ke String dan sebaliknya.
 */
class Converters {

    @TypeConverter
    fun fromNoteColor(color: NoteColor): String = color.name

    @TypeConverter
    fun toNoteColor(name: String): NoteColor =
        NoteColor.entries.firstOrNull { it.name == name } ?: NoteColor.DEFAULT
}
