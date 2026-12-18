package com.notecollege.app.data.model

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

/**
 * Warna aksen catatan — disimpan sebagai nama enum di DB.
 */
enum class NoteColor(val hex: String) {
    DEFAULT("#6B7280"),
    PURPLE("#8B5CF6"),
    GREEN("#10B981"),
    BLUE("#3B82F6"),
    ORANGE("#F59E0B"),
    RED("#EF4444"),
}

/**
 * Entitas catatan di Room database.
 */
@Entity(
    tableName = "notes",
    foreignKeys = [ForeignKey(
        entity        = Folder::class,
        parentColumns = ["id"],
        childColumns  = ["folderId"],
        onDelete      = ForeignKey.SET_NULL,
    )],
    indices = [
        Index("folderId"),
        Index("updatedAt"),
        Index("isPinned"),
    ],
)
data class Note(
    @PrimaryKey(autoGenerate = true)
    val id:        Long    = 0,
    val title:     String,
    /** Konten dalam format Markdown mentah */
    val content:   String  = "",
    val folderId:  Long?   = null,
    val tags:      String  = "",        // JSON: ["tag1","tag2"]
    val color:     NoteColor = NoteColor.DEFAULT,
    val isPinned:  Boolean = false,
    val deadline:  Long?   = null,      // epoch millis
    val createdAt: Long    = System.currentTimeMillis(),
    val updatedAt: Long    = System.currentTimeMillis(),
) {
    /** Cuplikan teks bersih, maks 100 karakter */
    fun preview(): String {
        val plain = content
            .lines()
            .filter { !it.startsWith("#") && !it.startsWith("```") }
            .joinToString(" ")
            .trim()
        return if (plain.length > 100) "${plain.take(100)}…" else plain
    }

    /** Estimasi waktu baca dalam menit (asumsi 200 kata/menit) */
    fun readTimeMinutes(): Int = (content.split("\\s+".toRegex()).size / 200).coerceAtLeast(1)
}
