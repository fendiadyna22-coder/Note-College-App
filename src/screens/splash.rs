// ─── Screen: Splash ───────────────────────────────────────────────────────────

use dioxus::prelude::*;
use dioxus_router::prelude::*;

use crate::app::Route;
use crate::db::{connection, folder_repo, note_repo};
use crate::state::app_state::AppState;

#[component]
pub fn SplashScreen() -> Element {
    let nav   = use_navigator();
    let state = use_context::<AppState>();

    // Muat data saat komponen pertama kali mount
    use_effect(move || {
        let nav   = nav.clone();
        let state = state.clone();

        async move {
            match connection::open_db() {
                Ok(conn) => {
                    // Muat catatan dan folder secara bersamaan
                    if let Ok(notes) = note_repo::get_all(&conn) {
                        *state.notes.write() = notes;
                    }
                    if let Ok(folders) = folder_repo::get_all(&conn) {
                        *state.folders.write() = folders;
                    }
                }
                Err(e) => {
                    *state.error_msg.write() = Some(format!("Gagal membuka database: {e}"));
                }
            }

            *state.is_loading.write() = false;
            nav.push(Route::Home {});
        }
    });

    rsx! {
        div { class: "screen screen--splash",

            div { class: "splash__logo",
                span { class: "splash__logo-icon", "📓" }
                span { class: "splash__logo-text", "Note College" }
            }

            p { class: "splash__tagline", "Catat. Organisir. Kuasai." }

            div { class: "splash__loader",
                div { class: "splash__loader-bar" }
            }
        }
    }
}
