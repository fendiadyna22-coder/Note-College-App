// ─── Screen: Search ───────────────────────────────────────────────────────────

use dioxus::prelude::*;
use dioxus_router::prelude::*;

use crate::app::Route;
use crate::components::{
    bottom_nav::BottomNav,
    note_card::NoteCard,
    top_app_bar::TopAppBar,
};
use crate::state::app_state::AppState;

#[component]
pub fn SearchScreen() -> Element {
    let nav   = use_navigator();
    let state = use_context::<AppState>();

    let query   = state.search_query.read().clone();
    let results = state.filtered_notes();
    let folders = state.folders.read().clone();

    rsx! {
        div { class: "screen screen--search",

            // ── App Bar dengan search bar ──
            TopAppBar {
                title:     "Cari".to_string(),
                show_back: true,
                on_back:   Some(EventHandler::new(move |_| nav.go_back())),
                actions:   None,
            }

            div { class: "screen__body",

                // ── Input pencarian ──
                div { class: "search-bar-wrapper",
                    input {
                        class:       "search-bar",
                        placeholder: "🔍  Cari catatan...",
                        autofocus:   true,
                        value:       "{query}",
                        oninput:     move |e| *state.search_query.write() = e.value(),
                    }
                    if !query.is_empty() {
                        button {
                            class: "search-bar__clear",
                            onclick: move |_| *state.search_query.write() = String::new(),
                            "✕"
                        }
                    }
                }

                // ── Hasil / riwayat ──
                if query.is_empty() {
                    p { class: "search__hint", "Ketik untuk mencari catatan..." }
                } else {
                    p { class: "search__count", "{results.len()} hasil ditemukan" }

                    div { class: "note-list scroll",
                        if results.is_empty() {
                            div { class: "empty-state",
                                p { "Tidak ada catatan yang cocok." }
                            }
                        }

                        for note in &results {
                            let folder_name = note.folder_id
                                .and_then(|fid| folders.iter().find(|f| f.id == fid))
                                .map(|f| f.name.clone());

                            NoteCard {
                                note:        note.clone(),
                                folder_name: folder_name,
                                on_tap:      move |id| nav.push(Route::NoteEdit { id }),
                                on_more:     move |_| {},
                            }
                        }
                    }
                }
            }

            BottomNav {}
        }
    }
}
