// ─── Model: Note ──────────────────────────────────────────────────────────────

use chrono::{DateTime, Local};
use serde::{Deserialize, Serialize};

// ─── Enum Warna Catatan ───────────────────────────────────────────────────────

#[derive(Debug, Clone, PartialEq, Serialize, Deserialize, Default)]
pub enum NoteColor {
    #[default]
    Default,
    Purple,
    Green,
    Blue,
    Orange,
    Red,
}

impl NoteColor {
    /// Kembalikan kode hex warna dot pada card
    pub fn as_hex(&self) -> &'static str {
        match self {
            NoteColor::Default => "#6B7280",
            NoteColor::Purple  => "#8B5CF6",
            NoteColor::Green   => "#10B981",
            NoteColor::Blue    => "#3B82F6",
            NoteColor::Orange  => "#F59E0B",
            NoteColor::Red     => "#EF4444",
        }
    }
}

// ─── Struct Note ──────────────────────────────────────────────────────────────

#[derive(Debug, Clone, Serialize, Deserialize)]
pub struct Note {
    pub id:         i64,
    pub title:      String,
    /// Konten dalam format Markdown mentah
    pub content:    String,
    pub folder_id:  Option<i64>,
    pub tags:       Vec<String>,
    pub color:      NoteColor,
    pub is_pinned:  bool,
    pub deadline:   Option<DateTime<Local>>,
    pub created_at: DateTime<Local>,
    pub updated_at: DateTime<Local>,
}

impl Note {
    /// Buat catatan baru dengan nilai default
    pub fn new(title: impl Into<String>) -> Self {
        let now = Local::now();
        Self {
            id:         0,
            title:      title.into(),
            content:    String::new(),
            folder_id:  None,
            tags:       vec![],
            color:      NoteColor::Default,
            is_pinned:  false,
            deadline:   None,
            created_at: now,
            updated_at: now,
        }
    }

    /// Ambil cuplikan isi catatan (maks. 100 karakter)
    pub fn preview(&self) -> String {
        let plain: String = self
            .content
            .lines()
            .filter(|l| !l.starts_with('#') && !l.starts_with("```"))
            .collect::<Vec<_>>()
            .join(" ");

        if plain.len() > 100 {
            format!("{}...", &plain[..100])
        } else {
            plain
        }
    }

    /// Estimasi waktu baca dalam menit (asumsi 200 kata/menit)
    pub fn read_time_minutes(&self) -> usize {
        let word_count = self.content.split_whitespace().count();
        (word_count / 200).max(1)
    }
}
