// ─── Util: Markdown ───────────────────────────────────────────────────────────

use pulldown_cmark::{html, Options, Parser};

/// Konversi teks Markdown ke HTML string
pub fn to_html(markdown: &str) -> String {
    let mut options = Options::empty();
    options.insert(Options::ENABLE_STRIKETHROUGH);
    options.insert(Options::ENABLE_TABLES);
    options.insert(Options::ENABLE_TASKLISTS);

    let parser = Parser::new_ext(markdown, options);
    let mut html_output = String::new();
    html::push_html(&mut html_output, parser);
    html_output
}

/// Hapus semua sintaks Markdown, kembalikan teks polos
pub fn strip(markdown: &str) -> String {
    markdown
        .lines()
        .map(|line| {
            // Hapus heading markers
            let line = line.trim_start_matches('#').trim();
            // Hapus bold/italic markers
            let line = line.replace("**", "").replace('*', "").replace("__", "");
            line
        })
        .collect::<Vec<_>>()
        .join(" ")
        .trim()
        .to_string()
}
