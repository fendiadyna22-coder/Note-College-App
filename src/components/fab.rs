// ─── Component: FAB (Floating Action Button) ──────────────────────────────────

use dioxus::prelude::*;

#[derive(Props, Clone, PartialEq)]
pub struct FabProps {
    pub on_click: EventHandler<()>,
    #[props(default = "+".to_string())]
    pub icon:     String,
    #[props(default = "Tambah".to_string())]
    pub label:    String,
}

#[component]
pub fn Fab(props: FabProps) -> Element {
    rsx! {
        button {
            class: "fab",
            aria_label: "{props.label}",
            onclick: move |_| props.on_click.call(()),
            span { class: "fab__icon", "{props.icon}" }
        }
    }
}
