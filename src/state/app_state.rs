// ─── App State (Global) ───────────────────────────────────────────────────────
// Semua state yang perlu dibagi antar screen disimpan di sini.
// Diinisialisasi sekali di App root dan disebarkan via Context.
// ──────────────────────────────────────────────────────────────────────────────

use dioxus::prelude::*;

use crate::models::{folder::Folder, note::Note};

// ─── Enum Filter Catatan ──────────────────────────────────────────────────────

#[derive(Debug, Clone, PartialEq, Default)]
pub enum NoteFilter {
    #[default]
    All,
    ByFolder(i64),
    ByTag(String),
    Pinned,
}

// ─── Enum Urutan Catatan ──────────────────────────────────────────────────────

#[derive(Debug, Clone, PartialEq, Default)]
pub enum SortOrder {
    #[default]
    Newest,
    Oldest,
    Alphabetical,
}

// ─── App State ────────────────────────────────────────────────────────────────

#[derive(Clone)]
pub struct AppState {
    // Data utama
    pub notes:   Signal<Vec<Note>>,
    pub folders: Signal<Vec<Folder>>,

    // Filter & pencarian
    pub filter:       Signal<NoteFilter>,
    pub sort_order:   Signal<SortOrder>,
    pub search_query: Signal<String>,

    // UI
    pub is_dark_mode: Signal<bool>,
    pub is_loading:   Signal<bool>,
    pub error_msg:    Signal<Option<String>>,
}

impl AppState {
    /// Inisialisasi state dengan nilai default
    pub fn init() -> Self {
        Self {
            notes:        Signal::new(vec![]),
            folders:      Signal::new(vec![]),
            filter:       Signal::new(NoteFilter::default()),
            sort_order:   Signal::new(SortOrder::default()),
            search_query: Signal::new(String::new()),
            is_dark_mode: Signal::new(false),
            is_loading:   Signal::new(true),
            error_msg:    Signal::new(None),
        }
    }

    /// Ambil catatan berdasarkan filter aktif
    pub fn filtered_notes(&self) -> Vec<Note> {
        let notes    = self.notes.read();
        let filter   = self.filter.read();
        let query    = self.search_query.read();
        let order    = self.sort_order.read();

        let mut result: Vec<Note> = notes
            .iter()
            .filter(|n| {
                // Filter berdasarkan kategori
                let category_match = match &*filter {
                    NoteFilter::All              => true,
                    NoteFilter::ByFolder(fid)    => n.folder_id == Some(*fid),
                    NoteFilter::ByTag(tag)       => n.tags.contains(tag),
                    NoteFilter::Pinned           => n.is_pinned,
                };

                // Filter berdasarkan query pencarian
                let search_match = if query.is_empty() {
                    true
                } else {
                    let q = query.to_lowercase();
                    n.title.to_lowercase().contains(&q)
                        || n.content.to_lowercase().contains(&q)
                };

                category_match && search_match
            })
            .cloned()
            .collect();

        // Terapkan urutan
        match *order {
            SortOrder::Newest       => result.sort_by(|a, b| b.updated_at.cmp(&a.updated_at)),
            SortOrder::Oldest       => result.sort_by(|a, b| a.updated_at.cmp(&b.updated_at)),
            SortOrder::Alphabetical => result.sort_by(|a, b| a.title.cmp(&b.title)),
        }

        // Pinned selalu di atas
        result.sort_by_key(|n| !n.is_pinned);

        result
    }
}
