// ─── Database Migrations ──────────────────────────────────────────────────────
// Jalankan DDL sekali saat pertama kali database dibuka.
// Gunakan IF NOT EXISTS agar aman dijalankan berulang kali.
// ──────────────────────────────────────────────────────────────────────────────

use anyhow::Result;
use rusqlite::Connection;

pub fn run(conn: &Connection) -> Result<()> {
    conn.execute_batch(
        "
        -- Tabel folder
        CREATE TABLE IF NOT EXISTS folders (
            id         INTEGER PRIMARY KEY AUTOINCREMENT,
            name       TEXT    NOT NULL,
            icon       TEXT    NOT NULL DEFAULT '📁',
            color      TEXT    NOT NULL DEFAULT '#4F46E5',
            created_at TEXT    NOT NULL
        );

        -- Tabel catatan
        CREATE TABLE IF NOT EXISTS notes (
            id         INTEGER PRIMARY KEY AUTOINCREMENT,
            title      TEXT    NOT NULL,
            content    TEXT    NOT NULL DEFAULT '',
            folder_id  INTEGER REFERENCES folders(id) ON DELETE SET NULL,
            tags       TEXT    NOT NULL DEFAULT '[]',   -- JSON array string
            color      TEXT    NOT NULL DEFAULT 'Default',
            is_pinned  INTEGER NOT NULL DEFAULT 0,
            deadline   TEXT,
            created_at TEXT    NOT NULL,
            updated_at TEXT    NOT NULL
        );

        -- Indeks untuk pencarian dan filter cepat
        CREATE INDEX IF NOT EXISTS idx_notes_folder    ON notes(folder_id);
        CREATE INDEX IF NOT EXISTS idx_notes_updated   ON notes(updated_at DESC);
        CREATE INDEX IF NOT EXISTS idx_notes_pinned    ON notes(is_pinned);
        ",
    )?;

    log::info!("Database migrations applied.");
    Ok(())
}
