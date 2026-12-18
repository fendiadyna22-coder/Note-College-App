// ─── Note College ─────────────────────────────────────────────────────────────
// Entry point aplikasi Android berbasis Dioxus Mobile
// ──────────────────────────────────────────────────────────────────────────────

#![allow(non_snake_case)]

mod app;
mod components;
mod db;
mod models;
mod screens;
mod state;
mod utils;

use dioxus::prelude::*;
use log::info;

fn main() {
    // Aktifkan logger untuk debug
    env_logger::Builder::from_env(
        env_logger::Env::default().default_filter_or("info"),
    )
    .init();

    info!("Note College starting...");

    // Jalankan aplikasi Dioxus pada platform mobile
    dioxus::launch(app::App);
}
