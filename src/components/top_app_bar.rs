// ─── Component: TopAppBar ─────────────────────────────────────────────────────

use dioxus::prelude::*;

#[derive(Props, Clone, PartialEq)]
pub struct TopAppBarProps {
    pub title:         String,
    /// Tampilkan tombol back (←)
    #[props(default = false)]
    pub show_back:     bool,
    pub on_back:       Option<EventHandler<()>>,
    /// Slot untuk ikon-ikon aksi di sisi kanan
    pub actions:       Option<Element>,
}

#[component]
pub fn TopAppBar(props: TopAppBarProps) -> Element {
    rsx! {
        header { class: "top-app-bar",

            // ── Kiri: tombol back atau spacer ──
            div { class: "top-app-bar__leading",
                if props.show_back {
                    button {
                        class: "top-app-bar__back",
                        onclick: move |_| {
                            if let Some(cb) = &props.on_back { cb.call(()); }
                        },
                        "←"
                    }
                }
            }

            // ── Tengah: judul ──
            h1 { class: "top-app-bar__title", "{props.title}" }

            // ── Kanan: slot aksi ──
            div { class: "top-app-bar__actions",
                if let Some(actions) = props.actions {
                    {actions}
                }
            }
        }
    }
}
