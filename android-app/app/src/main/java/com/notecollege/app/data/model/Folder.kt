package com.notecollege.app.data.model

import androidx.room.Entity
import androidx.room.PrimaryKey

/**
 * Entitas folder untuk mengelompokkan catatan.
 */
@Entity(tableName = "folders")
data class Folder(
    @PrimaryKey(autoGenerate = true)
    val id:        Long   = 0,
    val name:      String,
    /** Emoji atau karakter ikon */
    val icon:      String = "📁",
    /** Warna aksen hex, misal "#4F46E5" */
    val color:     String = "#4F46E5",
    val createdAt: Long   = System.currentTimeMillis(),
)
