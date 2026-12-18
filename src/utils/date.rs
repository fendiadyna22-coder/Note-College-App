// ─── Util: Date ───────────────────────────────────────────────────────────────

use chrono::{DateTime, Local};

/// Format waktu relatif: "2j lalu", "kemarin", "3 hari lalu"
pub fn relative_time(dt: &DateTime<Local>) -> String {
    let now     = Local::now();
    let diff    = now.signed_duration_since(*dt);
    let minutes = diff.num_minutes();
    let hours   = diff.num_hours();
    let days    = diff.num_days();

    if minutes < 1 {
        "baru saja".to_string()
    } else if minutes < 60 {
        format!("{} mnt lalu", minutes)
    } else if hours < 24 {
        format!("{} j lalu", hours)
    } else if days == 1 {
        "kemarin".to_string()
    } else if days < 7 {
        format!("{} hari lalu", days)
    } else {
        dt.format("%d %b %Y").to_string()
    }
}

/// Format deadline: "23:59 · Hari ini" atau "Sel, 20 Jan"
pub fn format_deadline(dt: &DateTime<Local>) -> String {
    let now  = Local::now();
    let diff = dt.signed_duration_since(now);

    let time_str = dt.format("%H:%M").to_string();

    if diff.num_days() == 0 {
        format!("{} · Hari ini", time_str)
    } else if diff.num_days() == 1 {
        format!("{} · Besok", time_str)
    } else if diff.num_days() < 0 {
        format!("{} · Terlambat!", time_str)
    } else {
        dt.format("%a, %d %b").to_string()
    }
}
