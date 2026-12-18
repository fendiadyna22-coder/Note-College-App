# Design System — Note College (Android · Rust)

## Brand Identity
- **App Name:** Note College
- **Tagline:** Catat. Organisir. Kuasai.
- **Target:** Mahasiswa (18–25 tahun)
- **Platform:** Android (min SDK 26 / Android 8.0)
- **Framework Rust:** Dioxus Mobile atau Tauri Android

---

## Color Palette

| Token             | Hex       | Penggunaan                        |
|-------------------|-----------|-----------------------------------|
| `primary`         | `#4F46E5` | Aksi utama, tombol, highlight     |
| `primary-light`   | `#818CF8` | Hover, badge, chip               |
| `primary-dark`    | `#3730A3` | Pressed state                    |
| `secondary`       | `#10B981` | Sukses, tag "selesai"            |
| `accent`          | `#F59E0B` | Deadline warning, bintang        |
| `danger`          | `#EF4444` | Hapus, error                     |
| `surface`         | `#FFFFFF` | Card background                  |
| `surface-dim`     | `#F3F4F6` | App background                   |
| `on-surface`      | `#111827` | Teks utama                       |
| `on-surface-sub`  | `#6B7280` | Teks sekunder/placeholder        |
| `divider`         | `#E5E7EB` | Garis pemisah                    |

### Dark Mode
| Token             | Hex       |
|-------------------|-----------|
| `surface`         | `#1F2937` |
| `surface-dim`     | `#111827` |
| `on-surface`      | `#F9FAFB` |
| `on-surface-sub`  | `#9CA3AF` |
| `divider`         | `#374151` |

---

## Typography

| Style         | Font            | Size | Weight | Line Height |
|---------------|-----------------|------|--------|-------------|
| Display       | Poppins         | 28sp | 700    | 36sp        |
| Headline      | Poppins         | 22sp | 600    | 30sp        |
| Title         | Poppins         | 18sp | 600    | 26sp        |
| Body Large    | Inter           | 16sp | 400    | 24sp        |
| Body          | Inter           | 14sp | 400    | 20sp        |
| Caption       | Inter           | 12sp | 400    | 16sp        |
| Label         | Inter           | 12sp | 500    | 16sp        |
| Code          | JetBrains Mono  | 13sp | 400    | 20sp        |

---

## Spacing & Grid

- **Base unit:** 4dp
- **Gutter:** 16dp
- **Card padding:** 16dp
- **Section gap:** 24dp
- **Screen padding horizontal:** 16dp

---

## Shape / Radius

| Komponen       | Radius  |
|----------------|---------|
| Card           | 12dp    |
| Button         | 10dp    |
| Chip/Badge     | 999dp   |
| Bottom Sheet   | 20dp (top only) |
| Input Field    | 8dp     |
| FAB            | 16dp    |
| Dialog         | 16dp    |

---

## Elevation / Shadow

| Level | dp  | Penggunaan              |
|-------|-----|-------------------------|
| 0     | 0   | Background              |
| 1     | 2   | Card resting            |
| 2     | 4   | Card pressed / FAB      |
| 3     | 8   | Dialog / Bottom Sheet   |

---

## Iconography

- **Library:** Material Symbols (Rounded)
- **Size default:** 24dp
- **Size small:** 20dp
- **Stroke:** 1.5

---

## Motion

| Jenis             | Durasi | Easing             |
|-------------------|--------|--------------------|
| Screen transition | 300ms  | EaseInOutCubic     |
| FAB expand        | 250ms  | EaseOutBack        |
| Card tap          | 100ms  | EaseInOut          |
| Toast appear      | 200ms  | EaseOut            |
| Shimmer loading   | 1200ms | Linear (loop)      |
