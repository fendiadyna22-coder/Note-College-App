// ─── Repository: Note ─────────────────────────────────────────────────────────
// Semua operasi CRUD catatan ke SQLite
// ──────────────────────────────────────────────────────────────────────────────

use anyhow::Result;
use chrono::Local;
use rusqlite::{params, Connection};

use crate::models::note::{Note, NoteColor};

// ─── Helpers ──────────────────────────────────────────────────────────────────

fn row_to_note(row: &rusqlite::Row<'_>) -> rusqlite::Result<Note> {
    let tags_json: String = row.get(5)?;
    let tags: Vec<String> = serde_json::from_str(&tags_json).unwrap_or_default();

    let color_str: String = row.get(6)?;
    let color = match color_str.as_str() {
        "Purple" => NoteColor::Purple,
        "Green"  => NoteColor::Green,
        "Blue"   => NoteColor::Blue,
        "Orange" => NoteColor::Orange,
        "Red"    => NoteColor::Red,
        _        => NoteColor::Default,
    };

    let created_str: String = row.get(9)?;
    let updated_str: String = row.get(10)?;

    Ok(Note {
        id:         row.get(0)?,
        title:      row.get(1)?,
        content:    row.get(2)?,
        folder_id:  row.get(3)?,
        is_pinned:  row.get::<_, i32>(4)? != 0,
        tags,
        color,
        deadline:   None, // TODO: parse dari row.get(8)
        created_at: created_str.parse().unwrap_or_else(|_| Local::now()),
        updated_at: updated_str.parse().unwrap_or_else(|_| Local::now()),
    })
}

// ─── CRUD ─────────────────────────────────────────────────────────────────────

/// Ambil semua catatan, diurutkan: pinned dulu, lalu terbaru
pub fn get_all(conn: &Connection) -> Result<Vec<Note>> {
    let mut stmt = conn.prepare(
        "SELECT id, title, content, folder_id, is_pinned,
                tags, color, deadline, created_at, updated_at
         FROM   notes
         ORDER  BY is_pinned DESC, updated_at DESC",
    )?;

    let notes = stmt
        .query_map([], row_to_note)?
        .collect::<rusqlite::Result<Vec<_>>>()?;

    Ok(notes)
}

/// Simpan catatan baru, kembalikan id yang digenerate
pub fn insert(conn: &Connection, note: &Note) -> Result<i64> {
    let now       = Local::now().to_rfc3339();
    let tags_json = serde_json::to_string(&note.tags)?;
    let color_str = format!("{:?}", note.color);

    conn.execute(
        "INSERT INTO notes
             (title, content, folder_id, is_pinned, tags, color, deadline, created_at, updated_at)
         VALUES (?1, ?2, ?3, ?4, ?5, ?6, ?7, ?8, ?9)",
        params![
            note.title,
            note.content,
            note.folder_id,
            note.is_pinned as i32,
            tags_json,
            color_str,
            note.deadline.as_ref().map(|d| d.to_rfc3339()),
            now,
            now,
        ],
    )?;

    Ok(conn.last_insert_rowid())
}

/// Perbarui catatan yang sudah ada
pub fn update(conn: &Connection, note: &Note) -> Result<()> {
    let updated_at = Local::now().to_rfc3339();
    let tags_json  = serde_json::to_string(&note.tags)?;
    let color_str  = format!("{:?}", note.color);

    conn.execute(
        "UPDATE notes
         SET    title      = ?1,
                content    = ?2,
                folder_id  = ?3,
                is_pinned  = ?4,
                tags       = ?5,
                color      = ?6,
                deadline   = ?7,
                updated_at = ?8
         WHERE  id = ?9",
        params![
            note.title,
            note.content,
            note.folder_id,
            note.is_pinned as i32,
            tags_json,
            color_str,
            note.deadline.as_ref().map(|d| d.to_rfc3339()),
            updated_at,
            note.id,
        ],
    )?;

    Ok(())
}

/// Hapus catatan berdasarkan id
pub fn delete(conn: &Connection, id: i64) -> Result<()> {
    conn.execute("DELETE FROM notes WHERE id = ?1", params![id])?;
    Ok(())
}

/// Cari catatan berdasarkan kata kunci (judul & isi)
pub fn search(conn: &Connection, query: &str) -> Result<Vec<Note>> {
    let pattern = format!("%{}%", query.to_lowercase());
    let mut stmt = conn.prepare(
        "SELECT id, title, content, folder_id, is_pinned,
                tags, color, deadline, created_at, updated_at
         FROM   notes
         WHERE  LOWER(title) LIKE ?1 OR LOWER(content) LIKE ?1
         ORDER  BY updated_at DESC",
    )?;

    let notes = stmt
        .query_map(params![pattern], row_to_note)?
        .collect::<rusqlite::Result<Vec<_>>>()?;

    Ok(notes)
}
