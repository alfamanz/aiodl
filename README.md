# AIODL — TikTok Downloader (Android Native)

Aplikasi Android native (Kotlin + Jetpack Compose) untuk mengunduh video TikTok **tanpa watermark** dan audio **MP3** memakai API publik gratis **[TikWM](https://www.tikwm.com/)**.

- **Package:** `com.salz.aiodl`
- **Min SDK:** 29 (Android 10) — **Target/Compile SDK:** 35
- **UI:** Material 3, tema dark neon (cyan/violet/pink), glass card

## Goals / Alur utama

1. Di aplikasi **TikTok**, buka video → tekan **panah Share** → pilih **AIODL**.
2. AIODL menerima link lewat share intent (`ACTION_SEND` text/plain), otomatis mengambil info via TikWM, lalu **langsung mengunduh video HD (tanpa watermark)**.
3. File disimpan ke **Galeri**: `DCIM/AIODL` untuk video (muncul di Google Photos/Galeri), `Music/AIODL` untuk MP3.
4. Progress unduhan tampil di aplikasi + notifikasi/snackbar saat selesai.

Bisa juga dipakai manual: tempel link TikTok di aplikasi → **Ambil Video** → pilih **Video HD**, **Video**, atau **MP3**.

## Fitur

- Share link TikTok langsung ke aplikasi → **auto-download ke galeri** (HD, fallback SD).
- Ambil info video via TikWM (`https://www.tikwm.com/api/?url=...&hd=1`): cover, judul, author, durasi, statistik.
- Unduh **Video HD** (`hdplay`), **Video SD** (`play`), dan **MP3** (`music`) langsung ke **MediaStore** (galeri) tanpa izin storage (scoped storage API 29+).
- **Preview** video di aplikasi sebelum mengunduh (Media3 ExoPlayer).
- Tombol "Buka di TikTok" untuk membuka link asli.
- Tema dark neon + animasi glow, kartu kaca.

## Struktur

```
app/src/main/java/com/salz/aiodl/
├── MainActivity.kt          # entry point, edge-to-edge, terima share intent TikTok
├── MainViewModel.kt         # state, panggil TikWM, auto-download dari share
├── data/
│   ├── TikWmApi.kt          # Retrofit interface (@GET api/)
│   ├── TikWmClient.kt       # OkHttp + Gson + base URL tikwm.com
│   ├── TikWmModels.kt       # model respons TikWM
│   └── GalleryDownloader.kt # unduh via OkHttp → MediaStore (Galeri)
└── ui/
    ├── AiodlScreen.kt       # UI Compose + progress + preview ExoPlayer
    └── theme/Theme.kt       # warna & tipografi
```

## Build APK lewat GitHub Actions

Workflow ada di `.github/workflows/build.yml` — jalan otomatis saat push ke `main` atau manual dari tab **Actions → Build Android APK → Run workflow**.

1. Buka tab **Actions** di repo GitHub.
2. Pilih **Build Android APK** → run terbaru yang sukses.
3. Unduh APK dari bagian **Artifacts** (`aiodl-debug-apk`).

## Build lokal (butuh JDK 17 + Android SDK 35 + Gradle 8.9)

```bash
gradle :app:assembleDebug
# APK: app/build/outputs/apk/debug/app-debug.apk
```

Workflow CI memakai versi terverifikasi: AGP 8.7.3, Gradle 8.9, Kotlin 2.0.21, JDK 17, compile/target SDK 35, min SDK 29.

## Catatan API TikWM

- Endpoint gratis tanpa API key: `GET https://www.tikwm.com/api/?url=<link_tiktok>&hd=1`
- Field penting: `data.hdplay`, `data.play`, `data.music`, `data.cover`, `data.author`, `data.title`, `data.duration`.
- TikWM adalah layanan pihak ketiga; jika rate limit/berubah, sesuaikan di `TikWmClient.kt`.
- Aplikasi ini tidak berafiliasi dengan TikTok/TikWM. Gunakan hanya untuk mengunduh konten yang memang boleh kamu simpan.
