// ─── Model: Folder ────────────────────────────────────────────────────────────

use chrono::{DateTime, Local};
use serde::{Deserialize, Serialize};

#[derive(Debug, Clone, Serialize, Deserialize)]
pub struct Folder {
    pub id:         i64,
    pub name:       String,
    /// Emoji atau nama icon (misal "📁" atau "science")
    pub icon:       String,
    /// Warna aksen folder dalam hex (misal "#4F46E5")
    pub color:      String,
    pub note_count: i64,
    pub created_at: DateTime<Local>,
}

impl Folder {
    /// Buat folder baru dengan nilai default
    pub fn new(name: impl Into<String>) -> Self {
        Self {
            id:         0,
            name:       name.into(),
            icon:       "📁".to_string(),
            color:      "#4F46E5".to_string(),
            note_count: 0,
            created_at: Local::now(),
        }
    }
}
