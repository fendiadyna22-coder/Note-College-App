// ─── Screen: Home ─────────────────────────────────────────────────────────────

use chrono::Local;
use dioxus::prelude::*;
use dioxus_router::prelude::*;

use crate::app::Route;
use crate::components::{
    bottom_nav::BottomNav,
    fab::Fab,
    note_card::NoteCard,
    top_app_bar::TopAppBar,
};
use crate::state::app_state::AppState;

#[component]
pub fn HomeScreen() -> Element {
    let nav   = use_navigator();
    let state = use_context::<AppState>();

    let notes      = state.notes.read();
    let folders    = state.folders.read();
    let today      = Local::now().format("EEEE, %d %b %Y").to_string();

    // Ambil 3 catatan terbaru untuk widget "Catatan Terbaru"
    let recent_notes: Vec<_> = state.filtered_notes().into_iter().take(3).collect();

    // Hitung deadline hari ini
    let deadlines_today: Vec<_> = notes
        .iter()
        .filter(|n| {
            n.deadline.map_or(false, |d| {
                d.date_naive() == Local::now().date_naive()
            })
        })
        .collect();

    rsx! {
        div { class: "screen screen--home",

            // ── App Bar ──
            TopAppBar {
                title: "Note College".to_string(),
                actions: rsx! {
                    button { class: "icon-btn", "🔔" }
                    button { class: "icon-btn", "👤" }
                },
            }

            div { class: "screen__body scroll",

                // ── Salam ──
                section { class: "home__greeting",
                    h2 { class: "home__greeting-name", "Selamat datang 👋" }
                    p  { class: "home__greeting-date", "{today}" }
                }

                // ── Stat cards ──
                div { class: "home__stats",
                    div { class: "stat-card",
                        span { class: "stat-card__value", "{notes.len()}" }
                        span { class: "stat-card__label", "Catatan" }
                    }
                    div { class: "stat-card",
                        span { class: "stat-card__value", "{folders.len()}" }
                        span { class: "stat-card__label", "Folder" }
                    }
                }

                // ── Alert deadline ──
                for note in &deadlines_today {
                    div { class: "home__deadline-alert",
                        span { "⚠️ Deadline hari ini: " }
                        strong { "{note.title}" }
                        if let Some(dl) = note.deadline {
                            span { " · {dl.format(\"%H:%M\")}" }
                        }
                    }
                }

                // ── Catatan terbaru ──
                div { class: "home__section-header",
                    h3 { "Catatan Terbaru" }
                    button {
                        class: "text-btn",
                        onclick: move |_| nav.push(Route::NoteList {}),
                        "Lihat semua"
                    }
                }

                for note in &recent_notes {
                    // Cari nama folder
                    let folder_name = note.folder_id
                        .and_then(|fid| folders.iter().find(|f| f.id == fid))
                        .map(|f| f.name.clone());

                    NoteCard {
                        note:        note.clone(),
                        folder_name: folder_name,
                        on_tap:      move |id| nav.push(Route::NoteEdit { id }),
                        on_more:     move |_id| { /* buka bottom sheet */ },
                    }
                }
            }

            // ── FAB ──
            Fab {
                on_click: move |_| nav.push(Route::NoteNew {}),
            }

            // ── Bottom Nav ──
            BottomNav {}
        }
    }
}
