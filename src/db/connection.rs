// ─── Database Connection ──────────────────────────────────────────────────────
// Membuka koneksi SQLite dan menjalankan migrasi awal
// ──────────────────────────────────────────────────────────────────────────────

use anyhow::Result;
use rusqlite::Connection;
use std::path::PathBuf;

use super::migrations;

/// Buka (atau buat) database SQLite di direktori data aplikasi
pub fn open_db() -> Result<Connection> {
    let path = db_path();
    let conn = Connection::open(&path)?;

    // Aktifkan WAL mode untuk performa lebih baik
    conn.execute_batch("PRAGMA journal_mode=WAL; PRAGMA foreign_keys=ON;")?;

    // Jalankan migrasi skema
    migrations::run(&conn)?;

    log::info!("Database opened at: {}", path.display());
    Ok(conn)
}

/// Lokasi file database (platform Android: /data/data/<package>/files/)
fn db_path() -> PathBuf {
    // Dioxus mobile menyediakan direktori data via env variable saat runtime
    let base = std::env::var("APP_DATA_DIR")
        .unwrap_or_else(|_| ".".to_string());

    PathBuf::from(base).join("note_college.db")
}
