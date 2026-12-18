// ─── Screen: NoteList ─────────────────────────────────────────────────────────

use dioxus::prelude::*;
use dioxus_router::prelude::*;

use crate::app::Route;
use crate::components::{
    bottom_nav::BottomNav,
    bottom_sheet::{BottomSheet, SheetItem},
    fab::Fab,
    filter_chip::FilterChip,
    note_card::NoteCard,
    top_app_bar::TopAppBar,
};
use crate::state::app_state::{AppState, NoteFilter, SortOrder};

#[component]
pub fn NoteListScreen() -> Element {
    let nav   = use_navigator();
    let state = use_context::<AppState>();

    // State lokal: id catatan yang sheet-nya terbuka
    let mut sheet_note_id = use_signal(|| None::<i64>);

    let notes   = state.filtered_notes();
    let folders = state.folders.read();

    rsx! {
        div { class: "screen screen--note-list",

            // ── App Bar ──
            TopAppBar {
                title:     "Semua Catatan".to_string(),
                show_back: true,
                on_back:   Some(EventHandler::new(move |_| nav.go_back())),
                actions: rsx! {
                    button { class: "icon-btn", "🔍" }
                    button { class: "icon-btn", "⋮"  }
                },
            }

            div { class: "screen__body",

                // ── Filter chips ──
                div { class: "filter-row scroll-x",
                    FilterChip {
                        label:     "Semua".to_string(),
                        is_active: *state.filter.read() == NoteFilter::All,
                        on_click:  move |_| *state.filter.write() = NoteFilter::All,
                    }
                    for folder in folders.iter() {
                        let fid   = folder.id;
                        let fname = folder.name.clone();
                        FilterChip {
                            label:     fname,
                            is_active: *state.filter.read() == NoteFilter::ByFolder(fid),
                            on_click:  move |_| *state.filter.write() = NoteFilter::ByFolder(fid),
                        }
                    }
                }

                // ── Sort dropdown ──
                div { class: "sort-row",
                    label { class: "sort-row__label", "Urutkan:" }
                    select {
                        class: "sort-row__select",
                        onchange: move |e| {
                            let order = match e.value().as_str() {
                                "oldest" => SortOrder::Oldest,
                                "alpha"  => SortOrder::Alphabetical,
                                _        => SortOrder::Newest,
                            };
                            *state.sort_order.write() = order;
                        },
                        option { value: "newest", "Terbaru" }
                        option { value: "oldest", "Terlama" }
                        option { value: "alpha",  "A–Z"     }
                    }
                }

                // ── Daftar catatan ──
                div { class: "note-list scroll",
                    if notes.is_empty() {
                        div { class: "empty-state",
                            p { "Belum ada catatan." }
                            button {
                                class: "primary-btn",
                                onclick: move |_| nav.push(Route::NoteNew {}),
                                "Buat Catatan Baru"
                            }
                        }
                    }

                    for note in &notes {
                        let folder_name = note.folder_id
                            .and_then(|fid| folders.iter().find(|f| f.id == fid))
                            .map(|f| f.name.clone());
                        let note_id = note.id;

                        NoteCard {
                            note:        note.clone(),
                            folder_name: folder_name,
                            on_tap:      move |id| nav.push(Route::NoteEdit { id }),
                            on_more:     move |_| *sheet_note_id.write() = Some(note_id),
                        }
                    }
                }
            }

            // ── FAB ──
            Fab { on_click: move |_| nav.push(Route::NoteNew {}) }

            // ── Bottom Sheet (opsi catatan) ──
            BottomSheet {
                is_open:  sheet_note_id.read().is_some(),
                title:    "Opsi Catatan".to_string(),
                on_close: move |_| *sheet_note_id.write() = None,
                children: rsx! {
                    SheetItem { icon: "✏️".into(),  label: "Edit".into(),             on_click: move |_| {} }
                    SheetItem { icon: "📌".into(),  label: "Pin ke atas".into(),      on_click: move |_| {} }
                    SheetItem { icon: "📋".into(),  label: "Duplikat".into(),         on_click: move |_| {} }
                    SheetItem { icon: "📤".into(),  label: "Bagikan".into(),          on_click: move |_| {} }
                    SheetItem { icon: "📁".into(),  label: "Pindah ke Folder".into(), on_click: move |_| {} }
                    SheetItem {
                        icon:      "🗑".into(),
                        label:     "Hapus".into(),
                        is_danger: true,
                        on_click:  move |_| {},
                    }
                },
            }

            // ── Bottom Nav ──
            BottomNav {}
        }
    }
}
