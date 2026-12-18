// ─── Component: BottomSheet ───────────────────────────────────────────────────
// Modal sheet yang muncul dari bawah layar dengan backdrop gelap.
// ──────────────────────────────────────────────────────────────────────────────

use dioxus::prelude::*;

#[derive(Props, Clone, PartialEq)]
pub struct BottomSheetProps {
    pub is_open:    bool,
    pub title:      String,
    pub on_close:   EventHandler<()>,
    pub children:   Element,
}

#[component]
pub fn BottomSheet(props: BottomSheetProps) -> Element {
    if !props.is_open {
        return rsx! { div {} };
    }

    rsx! {
        // ── Backdrop ──
        div {
            class: "bottom-sheet__backdrop",
            onclick: move |_| props.on_close.call(()),
        }

        // ── Sheet ──
        div { class: "bottom-sheet",

            // Handle bar
            div { class: "bottom-sheet__handle" }

            // Judul sheet
            p { class: "bottom-sheet__title", "{props.title}" }

            // Konten slot
            {props.children}
        }
    }
}

// ─── Component: SheetItem ─────────────────────────────────────────────────────

#[derive(Props, Clone, PartialEq)]
pub struct SheetItemProps {
    pub icon:       String,
    pub label:      String,
    #[props(default = false)]
    pub is_danger:  bool,
    pub on_click:   EventHandler<()>,
}

#[component]
pub fn SheetItem(props: SheetItemProps) -> Element {
    let class = if props.is_danger {
        "sheet-item sheet-item--danger"
    } else {
        "sheet-item"
    };

    rsx! {
        button {
            class: "{class}",
            onclick: move |_| props.on_click.call(()),
            span { class: "sheet-item__icon", "{props.icon}" }
            span { class: "sheet-item__label", "{props.label}" }
        }
    }
}
