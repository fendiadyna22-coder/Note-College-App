// ─── Repository: Folder ───────────────────────────────────────────────────────

use anyhow::Result;
use chrono::Local;
use rusqlite::{params, Connection};

use crate::models::folder::Folder;

// ─── Helper ───────────────────────────────────────────────────────────────────

fn row_to_folder(row: &rusqlite::Row<'_>) -> rusqlite::Result<Folder> {
    let created_str: String = row.get(4)?;
    Ok(Folder {
        id:         row.get(0)?,
        name:       row.get(1)?,
        icon:       row.get(2)?,
        color:      row.get(3)?,
        note_count: row.get(5).unwrap_or(0),
        created_at: created_str.parse().unwrap_or_else(|_| Local::now()),
    })
}

// ─── CRUD ─────────────────────────────────────────────────────────────────────

/// Ambil semua folder beserta jumlah catatan masing-masing
pub fn get_all(conn: &Connection) -> Result<Vec<Folder>> {
    let mut stmt = conn.prepare(
        "SELECT f.id, f.name, f.icon, f.color, f.created_at,
                COUNT(n.id) AS note_count
         FROM   folders f
         LEFT   JOIN notes n ON n.folder_id = f.id
         GROUP  BY f.id
         ORDER  BY f.name ASC",
    )?;

    let folders = stmt
        .query_map([], row_to_folder)?
        .collect::<rusqlite::Result<Vec<_>>>()?;

    Ok(folders)
}

/// Tambah folder baru, kembalikan id-nya
pub fn insert(conn: &Connection, folder: &Folder) -> Result<i64> {
    let now = Local::now().to_rfc3339();
    conn.execute(
        "INSERT INTO folders (name, icon, color, created_at)
         VALUES (?1, ?2, ?3, ?4)",
        params![folder.name, folder.icon, folder.color, now],
    )?;
    Ok(conn.last_insert_rowid())
}

/// Perbarui nama/icon/warna folder
pub fn update(conn: &Connection, folder: &Folder) -> Result<()> {
    conn.execute(
        "UPDATE folders SET name = ?1, icon = ?2, color = ?3 WHERE id = ?4",
        params![folder.name, folder.icon, folder.color, folder.id],
    )?;
    Ok(())
}

/// Hapus folder (catatan di dalamnya folder_id-nya jadi NULL)
pub fn delete(conn: &Connection, id: i64) -> Result<()> {
    conn.execute("DELETE FROM folders WHERE id = ?1", params![id])?;
    Ok(())
}
