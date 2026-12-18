// ─── Component: NoteCard ──────────────────────────────────────────────────────

use dioxus::prelude::*;

use crate::models::note::Note;
use crate::utils::date::relative_time;

#[derive(Props, Clone, PartialEq)]
pub struct NoteCardProps {
    pub note:          Note,
    pub folder_name:   Option<String>,
    pub on_tap:        EventHandler<i64>,
    pub on_more:       EventHandler<i64>,
}

#[component]
pub fn NoteCard(props: NoteCardProps) -> Element {
    let note        = &props.note;
    let dot_color   = note.color.as_hex();
    let preview     = note.preview();
    let time_label  = relative_time(&note.updated_at);
    let read_time   = note.read_time_minutes();
    let folder_name = props.folder_name.clone().unwrap_or_default();

    rsx! {
        // Card container
        div {
            class: "note-card",
            onclick: move |_| props.on_tap.call(note.id),

            // ── Header: dot warna + judul + tombol more ──
            div { class: "note-card__header",
                span {
                    class: "note-card__dot",
                    style: "background-color: {dot_color};",
                }
                span { class: "note-card__title", "{note.title}" }
                button {
                    class: "note-card__more",
                    onclick: move |e| {
                        e.stop_propagation();
                        props.on_more.call(note.id);
                    },
                    "⋮"
                }
            }

            // ── Cuplikan isi ──
            if !preview.is_empty() {
                p { class: "note-card__preview", "{preview}" }
            }

            // ── Footer: folder · waktu · estimasi baca ──
            div { class: "note-card__footer",
                if !folder_name.is_empty() {
                    span { class: "note-card__folder", "📁 {folder_name}" }
                    span { class: "note-card__sep", " · " }
                }
                span { class: "note-card__time", "{time_label}" }
                span { class: "note-card__sep", " · " }
                span { class: "note-card__read-time", "{read_time} mnt baca" }
            }
        }
    }
}
