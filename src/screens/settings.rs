// ─── Screen: Settings ─────────────────────────────────────────────────────────

use dioxus::prelude::*;
use dioxus_router::prelude::*;

use crate::components::{bottom_nav::BottomNav, top_app_bar::TopAppBar};
use crate::state::app_state::AppState;

#[component]
pub fn SettingsScreen() -> Element {
    let nav   = use_navigator();
    let state = use_context::<AppState>();

    let is_dark = *state.is_dark_mode.read();

    rsx! {
        div { class: "screen screen--settings",

            // ── App Bar ──
            TopAppBar {
                title:     "Pengaturan".to_string(),
                show_back: true,
                on_back:   Some(EventHandler::new(move |_| nav.go_back())),
                actions:   None,
            }

            div { class: "screen__body scroll",

                // ── TAMPILAN ──
                p { class: "settings__section-label", "TAMPILAN" }

                div { class: "settings__group",
                    SettingsRow {
                        icon:  "🌙",
                        label: "Mode Gelap",
                        trailing: rsx! {
                            input {
                                r#type:   "checkbox",
                                class:    "toggle",
                                checked:  is_dark,
                                onchange: move |_| {
                                    let cur = *state.is_dark_mode.read();
                                    *state.is_dark_mode.write() = !cur;
                                },
                            }
                        },
                    }
                    SettingsRow { icon: "🔤", label: "Ukuran Font" }
                }

                // ── CATATAN ──
                p { class: "settings__section-label", "CATATAN" }

                div { class: "settings__group",
                    SettingsRow { icon: "💾", label: "Auto-simpan",
                        trailing: rsx! {
                            input { r#type: "checkbox", class: "toggle", checked: true }
                        },
                    }
                    SettingsRow { icon: "📑", label: "Format Default" }
                    SettingsRow { icon: "🗑",  label: "Tempat Sampah"  }
                }

                // ── BACKUP ──
                p { class: "settings__section-label", "BACKUP & SINKRONISASI" }

                div { class: "settings__group",
                    SettingsRow { icon: "☁️",  label: "Backup ke Cloud" }
                    SettingsRow { icon: "📤", label: "Ekspor Catatan"   }
                    SettingsRow { icon: "📥", label: "Impor Catatan"    }
                }

                // ── LAINNYA ──
                p { class: "settings__section-label", "LAINNYA" }

                div { class: "settings__group",
                    SettingsRow { icon: "🔔", label: "Notifikasi"       }
                    SettingsRow { icon: "ℹ️",  label: "Tentang Aplikasi" }
                    button { class: "settings__row settings__row--danger",
                        span { "🚪" }
                        span { "Keluar" }
                    }
                }
            }

            BottomNav {}
        }
    }
}

// ─── Sub-komponen: SettingsRow ────────────────────────────────────────────────

#[derive(Props, Clone, PartialEq)]
struct SettingsRowProps {
    icon:     &'static str,
    label:    &'static str,
    trailing: Option<Element>,
}

#[component]
fn SettingsRow(props: SettingsRowProps) -> Element {
    rsx! {
        div { class: "settings__row",
            span { class: "settings__row-icon",  "{props.icon}"  }
            span { class: "settings__row-label", "{props.label}" }
            div { class: "settings__row-trailing",
                if let Some(el) = props.trailing {
                    {el}
                } else {
                    span { class: "settings__row-arrow", "›" }
                }
            }
        }
    }
}
