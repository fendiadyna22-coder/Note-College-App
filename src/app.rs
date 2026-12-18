// ─── App Root ─────────────────────────────────────────────────────────────────
// Komponen root: setup provider state global dan router utama
// ──────────────────────────────────────────────────────────────────────────────

use dioxus::prelude::*;
use dioxus_router::prelude::*;

use crate::screens::{
    folder::FolderScreen,
    home::HomeScreen,
    note_editor::NoteEditorScreen,
    note_list::NoteListScreen,
    search::SearchScreen,
    settings::SettingsScreen,
    splash::SplashScreen,
};
use crate::state::app_state::AppState;

// ─── Route Enum ───────────────────────────────────────────────────────────────

#[derive(Routable, Clone, PartialEq)]
pub enum Route {
    #[route("/")]
    Splash {},

    #[route("/home")]
    Home {},

    #[route("/notes")]
    NoteList {},

    #[route("/notes/new")]
    NoteNew {},

    #[route("/notes/:id")]
    NoteEdit { id: i64 },

    #[route("/folders")]
    Folder {},

    #[route("/folders/:id")]
    FolderDetail { id: i64 },

    #[route("/search")]
    Search {},

    #[route("/settings")]
    Settings {},
}

// ─── App Component ────────────────────────────────────────────────────────────

#[component]
pub fn App() -> Element {
    // Inisialisasi state global dan sediakan ke seluruh tree
    use_context_provider(|| AppState::init());

    rsx! {
        Router::<Route> {}
    }
}
