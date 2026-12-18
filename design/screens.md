# Screen Specifications — Note College

Semua ukuran dalam dp. Referensi layar: 360×800dp (Android standar).

---

## 1. Splash Screen

```
┌─────────────────────────────┐
│                             │
│                             │
│         ·  ·  ·             │  ← background: primary #4F46E5
│                             │
│      ┌──────────┐           │
│      │  📓  NC  │           │  ← Logo (80×80dp), teks "Note College"
│      └──────────┘           │     font: Poppins 22sp Bold, warna white
│                             │
│   Catat. Organisir. Kuasai. │  ← Tagline, Inter 14sp, white/70%
│                             │
│                             │
│        ████████             │  ← Loading bar animasi (width: 120dp)
│                             │
└─────────────────────────────┘
```

**Behavior:** Auto-navigate ke Home setelah 2 detik atau saat data selesai dimuat.

---

## 2. Home Screen (Dashboard)

```
┌─────────────────────────────┐
│ ☰  Note College      🔔 👤  │  ← TopAppBar: surface, elevation 1
├─────────────────────────────┤
│                             │
│  Selamat datang, Farhan 👋  │  ← Headline 22sp
│  Kamis, 18 Des 2026         │  ← Caption, on-surface-sub
│                             │
│ ┌──────────┐ ┌──────────┐  │
│ │ 📝 24    │ │ 📁 6     │  │  ← Stat cards: total catatan / folder
│ │ Catatan  │ │ Folder   │  │     Card 160×88dp, radius 12dp
│ └──────────┘ └──────────┘  │
│                             │
│ ┌──────────────────────────┐│
│ │ ⚠️  Deadline Hari Ini   ││  ← Alert card: accent bg-light
│ │ Tugas Fisika · 23:59    ││     radius 12dp, border accent
│ └──────────────────────────┘│
│                             │
│  Catatan Terbaru       Lihat│  ← Section header + text button
│                             │
│ ┌──────────────────────────┐│
│ │ 📄 Algoritma Sorting     ││  ← NoteCard (lihat komponen)
│ │ Ilmu Komputer · 2j lalu  ││
│ └──────────────────────────┘│
│ ┌──────────────────────────┐│
│ │ 📄 Hukum Newton          ││
│ │ Fisika · kemarin         ││
│ └──────────────────────────┘│
│                             │
│           [+]               │  ← FAB primary, 56dp, bottom-right
└─────────────────────────────┘
│ 🏠  📁  🔍  ⚙️            │  ← Bottom Navigation
└─────────────────────────────┘
```

---

## 3. Note List Screen (Semua Catatan)

```
┌─────────────────────────────┐
│ ←  Semua Catatan     🔍  ⋮  │  ← TopAppBar
├─────────────────────────────┤
│ ┌──┐ ┌──────┐ ┌──────┐     │
│ │All│ │Kuliah│ │Tugas │ ... │  ← Filter chips (scrollable horizontal)
│ └──┘ └──────┘ └──────┘     │
│                             │
│  Urutkan: Terbaru  ▼        │  ← Sort dropdown
│                             │
│ ┌──────────────────────────┐│
│ │ 🟣 Algoritma Sorting     ││  ← NoteCard
│ │ Folder: Ilmu Komputer    ││     color-dot = kategori
│ │ Senin · 3 min baca  ⋮   ││     trailing: more menu
│ └──────────────────────────┘│
│ ┌──────────────────────────┐│
│ │ 🟢 Fotosintesis           ││
│ │ Folder: Biologi          ││
│ │ Selasa · 5 min baca ⋮   ││
│ └──────────────────────────┘│
│          ... (scroll)       │
│                             │
│           [+]               │  ← FAB
└─────────────────────────────┘
│ 🏠  📁  🔍  ⚙️            │
└─────────────────────────────┘
```

---

## 4. Note Editor Screen

```
┌─────────────────────────────┐
│ ←  Edit Catatan    💾  ⋮   │  ← TopAppBar (save icon selalu visible)
├─────────────────────────────┤
│                             │
│  [Judul catatan...]         │  ← Input judul: Poppins 20sp, no border
│                             │
│  📁 Ilmu Komputer   🏷 +tag │  ← Folder picker + Tag chips row
│  ─────────────────────────  │
│                             │
│ ┌──────────────────────────┐│  ← Toolbar format (scrollable)
│ │ B  I  U  H1 H2 • {} 🖼  ││     Bold, Italic, Underline, Heading,
│ └──────────────────────────┘│     List, Code block, Image
│                             │
│  Isi catatan di sini...     │  ← Rich text editor area
│                             │  ← Markdown render on/off toggle
│  > Ini adalah blockquote    │
│                             │
│  ```rust                    │  ← Code block dengan syntax highlight
│  fn main() {                │
│    println!("Hello!");      │
│  }                          │
│  ```                        │
│                             │
│                             │
│  ⏰ Deadline: Tambahkan     │  ← Deadline row (opsional)
│                             │
└─────────────────────────────┘
```

---

## 5. Folder Screen

```
┌─────────────────────────────┐
│ ☰  Folder            + 🔍  │
├─────────────────────────────┤
│                             │
│ ┌──────────┐ ┌──────────┐  │
│ │ 📁       │ │ 📁       │  │  ← Grid 2 kolom, card 160×120dp
│ │ Ilmu     │ │ Fisika   │  │
│ │ Komputer │ │          │  │
│ │ 8 catatan│ │ 5 catatan│  │
│ └──────────┘ └──────────┘  │
│ ┌──────────┐ ┌──────────┐  │
│ │ 📁       │ │ ➕       │  │  ← Kartu terakhir: buat folder baru
│ │ Biologi  │ │ Folder   │  │
│ │ 3 catatan│ │ Baru     │  │
│ └──────────┘ └──────────┘  │
│                             │
└─────────────────────────────┘
│ 🏠  📁  🔍  ⚙️            │
└─────────────────────────────┘
```

---

## 6. Search Screen

```
┌─────────────────────────────┐
│ ←  ┌──────────────────────┐ │  ← Search bar autofocus
│    │ 🔍 Cari catatan...   │ │
│    └──────────────────────┘ │
├─────────────────────────────┤
│                             │
│  Pencarian Terakhir         │  ← Jika kosong: riwayat + saran
│  • Algoritma Sorting        │
│  • Hukum Newton             │
│                             │
│  ───  Hasil (saat ada input)│
│                             │
│ ┌──────────────────────────┐│
│ │ 📄 Algoritma **Sort**ing ││  ← Highlight kata kunci
│ │ ...metode **sort** O(n)  ││
│ └──────────────────────────┘│
└─────────────────────────────┘
```

---

## 7. Settings Screen

```
┌─────────────────────────────┐
│ ←  Pengaturan               │
├─────────────────────────────┤
│ 👤 Farhan Maulana           │  ← Profile row
│    farhan@email.com         │
├─────────────────────────────┤
│  TAMPILAN                   │  ← Section label (Caption, uppercase)
│  🌙 Mode Gelap         ◉    │  ← Toggle
│  🔤 Ukuran Font         >   │  ← Navigate
├─────────────────────────────┤
│  CATATAN                    │
│  💾 Auto-simpan        ◉    │
│  📑 Format Default      >   │
│  🗑  Tempat Sampah      >   │
├─────────────────────────────┤
│  BACKUP & SINKRONISASI      │
│  ☁️  Backup ke Cloud    >   │
│  📤 Ekspor Catatan      >   │
│  📥 Impor Catatan       >   │
├─────────────────────────────┤
│  LAINNYA                    │
│  🔔 Notifikasi          >   │
│  ℹ️  Tentang Aplikasi   >   │
│  🚪 Keluar                  │
└─────────────────────────────┘
│ 🏠  📁  🔍  ⚙️            │
└─────────────────────────────┘
```

---

## 8. Bottom Sheet — Opsi Catatan

```
┌─────────────────────────────┐
│          ───                │  ← Handle bar
│  Algoritma Sorting          │  ← Judul catatan
│                             │
│  ✏️  Edit                   │
│  📌 Pin ke atas             │
│  📋 Duplikat                │
│  📤 Bagikan                 │
│  📁 Pindah ke Folder        │
│  🗑  Hapus                  │  ← warna danger
└─────────────────────────────┘
```

---

## NoteCard Component

```
┌──────────────────────────────┐
│ ● Judul Catatan          ⋮  │  ← ● = warna kategori (12dp dot)
│                              │     Judul: Title 16sp, Bold
│   Cuplikan isi catatan...    │  ← Body 14sp, max 2 baris, ellipsis
│   ...terpotong               │
│                              │
│  📁 Nama Folder  ·  2j lalu  │  ← Caption, on-surface-sub
└──────────────────────────────┘
  Card: width=full, padding=16dp, radius=12dp, elevation=1
```

---

## Bottom Navigation

| Tab    | Icon                      | Label    |
|--------|---------------------------|----------|
| Home   | home (filled saat aktif)  | Beranda  |
| Folder | folder                    | Folder   |
| Search | search                    | Cari     |
| Setting| settings                  | Setelan  |

- Tinggi: 56dp
- Active tint: `primary`
- Inactive tint: `on-surface-sub`
- Indicator pill di bawah icon aktif: `primary-light/20%`, radius 999dp, 64×32dp
