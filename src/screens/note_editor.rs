// ─── Screen: NoteEditor ───────────────────────────────────────────────────────
// Digunakan untuk membuat catatan baru (id = None) maupun mengedit (id = Some)
// ──────────────────────────────────────────────────────────────────────────────

use dioxus::prelude::*;
use dioxus_router::prelude::*;

use crate::components::{
    editor_toolbar::{EditorToolbar, FormatAction},
    top_app_bar::TopAppBar,
};
use crate::db::{connection, note_repo};
use crate::models::note::Note;
use crate::state::app_state::AppState;

#[derive(Props, Clone, PartialEq)]
pub struct NoteEditorProps {
    pub id: Option<i64>,
}

#[component]
pub fn NoteEditorScreen(props: NoteEditorProps) -> Element {
    let nav   = use_navigator();
    let state = use_context::<AppState>();

    // State lokal editor
    let mut title   = use_signal(String::new);
    let mut content = use_signal(String::new);
    let mut is_dirty = use_signal(|| false);

    // Jika edit mode, isi form dengan data catatan yang ada
    use_effect(move || {
        if let Some(id) = props.id {
            let notes = state.notes.read();
            if let Some(note) = notes.iter().find(|n| n.id == id) {
                *title.write()   = note.title.clone();
                *content.write() = note.content.clone();
            }
        }
    });

    // Simpan catatan ke DB dan update state
    let handle_save = move |_| {
        let title_val   = title.read().clone();
        let content_val = content.read().clone();

        if title_val.trim().is_empty() {
            return; // Jangan simpan jika judul kosong
        }

        let mut note = Note::new(title_val.trim());
        note.content = content_val;

        if let Some(id) = props.id {
            note.id = id;
        }

        let state = state.clone();
        async move {
            if let Ok(conn) = connection::open_db() {
                if props.id.is_some() {
                    let _ = note_repo::update(&conn, &note);
                } else {
                    if let Ok(new_id) = note_repo::insert(&conn, &note) {
                        note.id = new_id;
                    }
                }

                // Refresh daftar catatan di state global
                if let Ok(notes) = note_repo::get_all(&conn) {
                    *state.notes.write() = notes;
                }
            }
        }
    };

    // Handle aksi toolbar format (tambahkan sintaks Markdown ke konten)
    let handle_format = move |action: FormatAction| {
        let snippet = match action {
            FormatAction::Bold        => "**teks**",
            FormatAction::Italic      => "*teks*",
            FormatAction::Underline   => "__teks__",
            FormatAction::Heading1    => "\n# Heading 1\n",
            FormatAction::Heading2    => "\n## Heading 2\n",
            FormatAction::BulletList  => "\n- Item\n",
            FormatAction::CodeBlock   => "\n```rust\n// kode di sini\n```\n",
            FormatAction::InsertImage => "![alt](url)",
        };
        content.write().push_str(snippet);
        *is_dirty.write() = true;
    };

    rsx! {
        div { class: "screen screen--editor",

            // ── App Bar ──
            TopAppBar {
                title:     if props.id.is_some() { "Edit Catatan" } else { "Catatan Baru" }.to_string(),
                show_back: true,
                on_back:   Some(EventHandler::new(move |_| nav.go_back())),
                actions: rsx! {
                    button {
                        class: "icon-btn",
                        onclick: handle_save,
                        "💾"
                    }
                    button { class: "icon-btn", "⋮" }
                },
            }

            div { class: "editor__body",

                // ── Input judul ──
                input {
                    class:       "editor__title-input",
                    placeholder: "Judul catatan...",
                    value:       "{title}",
                    oninput:     move |e| {
                        *title.write()    = e.value();
                        *is_dirty.write() = true;
                    },
                }

                // ── Toolbar format ──
                EditorToolbar { on_action: handle_format }

                // ── Area teks ──
                textarea {
                    class:       "editor__content-area",
                    placeholder: "Tulis catatan di sini... (Markdown didukung)",
                    value:       "{content}",
                    oninput:     move |e| {
                        *content.write()  = e.value();
                        *is_dirty.write() = true;
                    },
                }
            }
        }
    }
}
