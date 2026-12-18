// ─── Component: BottomNav ─────────────────────────────────────────────────────

use dioxus::prelude::*;
use dioxus_router::prelude::*;

use crate::app::Route;

#[derive(Debug, Clone, PartialEq)]
struct NavItem {
    icon:   &'static str,
    label:  &'static str,
    route:  Route,
}

#[component]
pub fn BottomNav() -> Element {
    let nav = use_navigator();
    let items = vec![
        NavItem { icon: "🏠", label: "Beranda",  route: Route::Home {} },
        NavItem { icon: "📁", label: "Folder",   route: Route::Folder {} },
        NavItem { icon: "🔍", label: "Cari",     route: Route::Search {} },
        NavItem { icon: "⚙️", label: "Setelan",  route: Route::Settings {} },
    ];

    rsx! {
        nav { class: "bottom-nav",
            for item in items {
                button {
                    class: "bottom-nav__item",
                    onclick: {
                        let route = item.route.clone();
                        let nav   = nav.clone();
                        move |_| nav.push(route.clone())
                    },
                    span { class: "bottom-nav__icon", "{item.icon}" }
                    span { class: "bottom-nav__label", "{item.label}" }
                }
            }
        }
    }
}
