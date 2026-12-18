# 📓 Note College — Android (Kotlin + Jetpack Compose)

Aplikasi catatan Android native untuk mahasiswa.

## Stack

| Layer         | Teknologi                       |
|---------------|---------------------------------|
| Bahasa        | Kotlin                          |
| UI            | Jetpack Compose + Material 3    |
| Arsitektur    | MVVM + Repository Pattern       |
| Database      | Room (SQLite)                   |
| DI            | Hilt                            |
| State         | StateFlow + collectAsState      |
| Navigasi      | Navigation Compose              |
| Async         | Kotlin Coroutines               |
| Markdown      | Markwon                         |
| Min SDK       | 26 (Android 8.0)                |

## Cara Buka di Android Studio

1. Buka **Android Studio** (Hedgehog / Iguana ke atas)
2. Pilih **File → Open** → pilih folder `android-app/`
3. Tunggu Gradle sync selesai (~1–3 menit, download dependensi)
4. Jalankan di emulator atau device:
   - Klik tombol ▶️ (Run)
   - Atau `Shift+F10`

## Struktur

```
app/src/main/
├── AndroidManifest.xml
├── java/com/notecollege/app/
│   ├── MainActivity.kt         ← entry point
│   ├── NoteCollegeApp.kt       ← Application (Hilt)
│   ├── data/
│   │   ├── model/              ← Note.kt, Folder.kt
│   │   ├── db/                 ← Room DAO, Database, Module
│   │   └── repository/         ← NoteRepository, FolderRepository
│   ├── viewmodel/
│   │   └── NoteViewModel.kt    ← MVVM ViewModel + UI State
│   └── ui/
│       ├── NavGraph.kt         ← routing semua screen
│       ├── theme/              ← Color, Type, Theme
│       ├── components/         ← NoteCard, BottomNavBar, OptionsSheet
│       └── screens/            ← Home, NoteList, Editor, Folder, Search, Settings
└── res/
    └── values/                 ← strings.xml, themes.xml
```

## Font

Unduh dan letakkan di `app/src/main/res/font/`:
- `poppins_regular.ttf`
- `poppins_semibold.ttf`
- `poppins_bold.ttf`
- `inter_regular.ttf`
- `inter_medium.ttf`
- `inter_semibold.ttf`

Sumber: [Google Fonts](https://fonts.google.com)
