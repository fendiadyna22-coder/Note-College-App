// ─── Screen: Folder ───────────────────────────────────────────────────────────

use dioxus::prelude::*;
use dioxus_router::prelude::*;

use crate::app::Route;
use crate::components::{
    bottom_nav::BottomNav,
    folder_card::FolderCard,
    top_app_bar::TopAppBar,
};
use crate::db::{connection, folder_repo};
use crate::models::folder::Folder;
use crate::state::app_state::AppState;

#[component]
pub fn FolderScreen() -> Element {
    let nav   = use_navigator();
    let state = use_context::<AppState>();

    // State lokal: modal buat folder baru
    let mut show_new_dialog = use_signal(|| false);
    let mut new_folder_name = use_signal(String::new);

    let folders = state.folders.read().clone();

    // Simpan folder baru
    let handle_create = move |_| {
        let name = new_folder_name.read().trim().to_string();
        if name.is_empty() {
            return;
        }

        let state = state.clone();
        async move {
            if let Ok(conn) = connection::open_db() {
                let folder = Folder::new(&name);
                let _ = folder_repo::insert(&conn, &folder);

                if let Ok(updated) = folder_repo::get_all(&conn) {
                    *state.folders.write() = updated;
                }
            }
            *show_new_dialog.write() = false;
            *new_folder_name.write() = String::new();
        }
    };

    rsx! {
        div { class: "screen screen--folder",

            // ── App Bar ──
            TopAppBar {
                title:   "Folder".to_string(),
                actions: rsx! {
                    button {
                        class: "icon-btn",
                        onclick: move |_| *show_new_dialog.write() = true,
                        "+"
                    }
                    button { class: "icon-btn", "🔍" }
                },
            }

            div { class: "screen__body",

                // ── Grid folder ──
                div { class: "folder-grid",
                    for folder in &folders {
                        FolderCard {
                            folder:  folder.clone(),
                            on_tap:  move |id| nav.push(Route::FolderDetail { id }),
                            on_more: move |_id| {},
                        }
                    }

                    // ── Kartu "Folder Baru" ──
                    button {
                        class: "folder-card folder-card--new",
                        onclick: move |_| *show_new_dialog.write() = true,
                        span { "➕" }
                        span { "Folder Baru" }
                    }
                }
            }

            // ── Dialog buat folder ──
            if *show_new_dialog.read() {
                div { class: "dialog-backdrop",
                    onclick: move |_| *show_new_dialog.write() = false,
                }
                div { class: "dialog",
                    h3 { class: "dialog__title", "Folder Baru" }
                    input {
                        class:       "dialog__input",
                        placeholder: "Nama folder...",
                        autofocus:   true,
                        oninput:     move |e| *new_folder_name.write() = e.value(),
                    }
                    div { class: "dialog__actions",
                        button {
                            class: "text-btn",
                            onclick: move |_| *show_new_dialog.write() = false,
                            "Batal"
                        }
                        button {
                            class: "primary-btn",
                            onclick: handle_create,
                            "Buat"
                        }
                    }
                }
            }

            // ── Bottom Nav ──
            BottomNav {}
        }
    }
}
