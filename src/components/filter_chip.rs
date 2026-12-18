// ─── Component: FilterChip ────────────────────────────────────────────────────

use dioxus::prelude::*;

#[derive(Props, Clone, PartialEq)]
pub struct FilterChipProps {
    pub label:      String,
    pub is_active:  bool,
    pub on_click:   EventHandler<()>,
}

#[component]
pub fn FilterChip(props: FilterChipProps) -> Element {
    let class = if props.is_active {
        "filter-chip filter-chip--active"
    } else {
        "filter-chip"
    };

    rsx! {
        button {
            class: "{class}",
            onclick: move |_| props.on_click.call(()),
            "{props.label}"
        }
    }
}
