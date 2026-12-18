// ─── Component: EditorToolbar ─────────────────────────────────────────────────
// Toolbar format teks di screen editor catatan
// ──────────────────────────────────────────────────────────────────────────────

use dioxus::prelude::*;

#[derive(Debug, Clone, PartialEq)]
pub enum FormatAction {
    Bold,
    Italic,
    Underline,
    Heading1,
    Heading2,
    BulletList,
    CodeBlock,
    InsertImage,
}

#[derive(Props, Clone, PartialEq)]
pub struct EditorToolbarProps {
    pub on_action: EventHandler<FormatAction>,
}

#[component]
pub fn EditorToolbar(props: EditorToolbarProps) -> Element {
    // Daftar tombol: (ikon/label, aksi)
    let buttons: Vec<(&str, FormatAction)> = vec![
        ("B",   FormatAction::Bold),
        ("I",   FormatAction::Italic),
        ("U",   FormatAction::Underline),
        ("H1",  FormatAction::Heading1),
        ("H2",  FormatAction::Heading2),
        ("•",   FormatAction::BulletList),
        ("{}",  FormatAction::CodeBlock),
        ("🖼",  FormatAction::InsertImage),
    ];

    rsx! {
        div { class: "editor-toolbar",
            for (label, action) in buttons {
                button {
                    class: "editor-toolbar__btn",
                    onclick: {
                        let action = action.clone();
                        move |_| props.on_action.call(action.clone())
                    },
                    "{label}"
                }
            }
        }
    }
}
