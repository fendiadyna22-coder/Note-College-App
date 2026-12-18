// ─── Component: FolderCard ────────────────────────────────────────────────────

use dioxus::prelude::*;

use crate::models::folder::Folder;

#[derive(Props, Clone, PartialEq)]
pub struct FolderCardProps {
    pub folder:   Folder,
    pub on_tap:   EventHandler<i64>,
    pub on_more:  EventHandler<i64>,
}

#[component]
pub fn FolderCard(props: FolderCardProps) -> Element {
    let folder = &props.folder;

    rsx! {
        div {
            class: "folder-card",
            style: "border-top: 4px solid {folder.color};",
            onclick: move |_| props.on_tap.call(folder.id),

            // ── Icon & nama ──
            div { class: "folder-card__icon", "{folder.icon}" }
            p   { class: "folder-card__name", "{folder.name}" }
            p   { class: "folder-card__count", "{folder.note_count} catatan" }

            // ── Tombol more ──
            button {
                class: "folder-card__more",
                onclick: move |e| {
                    e.stop_propagation();
                    props.on_more.call(folder.id);
                },
                "⋮"
            }
        }
    }
}
