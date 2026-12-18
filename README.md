# GALAXY PROJECT

Aplikasi Android Native (Kotlin, XML + ViewBinding) — tema anime gelap dengan video background, dashboard tools, dan beberapa fitur yang benar-benar berfungsi.

## Spesifikasi

- Bahasa: Kotlin (native Android), **bukan** Flutter / React Native / WebView
- UI: XML Layout + ViewBinding (**bukan** Jetpack Compose)
- `minSdk 24`, `targetSdk 34`, `compileSdk 34`
- Package: `com.galaxy.project`

## Cara Pasang Video Background

Aplikasi ini tidak menyertakan video (karena video adalah milik Anda sendiri). Agar video muncul di Splash & Dashboard:

1. Siapkan file video Anda (disarankan durasi pendek, di-loop, resolusi tidak terlalu besar agar APK ringan).
2. Beri nama file persis: **`bg_video.mp4`**
3. Taruh di folder: `app/src/main/res/raw/bg_video.mp4`
4. Build ulang aplikasi.

Jika file video **tidak ada** atau gagal dimuat, aplikasi otomatis fallback ke background hitam `#0A0A0A` — **tidak akan crash**.

## Cara Build APK

### Opsi 1 — Lewat GitHub Actions (otomatis)

1. Upload seluruh folder ini ke repository GitHub Anda.
2. Buka tab **Actions** di GitHub, workflow **"Build APK"** akan otomatis berjalan setiap push ke branch `main`/`master`, atau jalankan manual lewat **"Run workflow"**.
3. Setelah selesai, unduh hasilnya di bagian **Artifacts** → `app-debug` (berisi `app-debug.apk`).

### Opsi 2 — Lewat Android Studio

1. Buka folder project ini dengan **Android Studio** (versi terbaru, disarankan Android Studio Koala/Ladybug ke atas).
2. Tunggu proses Gradle Sync selesai (Android Studio otomatis membuat `gradlew` & wrapper jika belum ada).
3. Klik **Run ▶** atau **Build → Build Bundle(s)/APK(s) → Build APK(s)**.

### Opsi 3 — Lewat Terminal (jika Gradle sudah terpasang di sistem)

```bash
gradle wrapper --gradle-version 8.5
./gradlew assembleDebug
```

APK hasil build akan ada di:
```
app/build/outputs/apk/debug/app-debug.apk
```

## Daftar Fitur

| Fitur | Activity | Keterangan |
|---|---|---|
| Info HP | `InfoActivity` | Model, versi Android, RAM, storage — data asli perangkat |
| Senter | `FlashActivity` | Torch ON/OFF asli via `CameraManager`, minta izin kamera saat dipakai |
| Kalkulator | `CalculatorActivity` | Evaluator ekspresi matematika asli (+, −, ×, ÷, %, kurung) |
| Catatan | `NotesActivity` | Tambah / hapus catatan, tersimpan lokal (SharedPreferences) |
| Batre Pengguna | `BatteryActivity` | Persen, status cas, suhu, voltase, kesehatan — live via `BroadcastReceiver` |
| Jam Pengguna | `JamActivity` | Jam digital detik-an, zona WIB (Asia/Jakarta), update tiap 1 detik |
| Jadwal Sholat | `ScheduleActivity` | Jadwal statis wilayah Jakarta |
| Market | `MarketActivity` | Data harga saham dummy |
| Riwayat | `HistoryActivity` | Mencatat aktivitas fitur apa saja yang dibuka pengguna |

## Struktur Project

```
GalaxyProject/
├── settings.gradle
├── build.gradle
├── gradle.properties
├── app/
│   ├── build.gradle
│   ├── proguard-rules.pro
│   └── src/main/
│       ├── AndroidManifest.xml
│       ├── java/com/galaxy/project/
│       │   ├── MainActivity.kt         (Splash + Dashboard + Video)
│       │   ├── JamActivity.kt
│       │   ├── BatteryActivity.kt
│       │   ├── InfoActivity.kt
│       │   ├── FlashActivity.kt
│       │   ├── CalculatorActivity.kt
│       │   ├── NotesActivity.kt
│       │   ├── ScheduleActivity.kt
│       │   ├── MarketActivity.kt
│       │   ├── HistoryActivity.kt
│       │   └── ... (model & adapter)
│       └── res/
│           ├── layout/
│           ├── values/
│           ├── drawable/
│           ├── mipmap-*/
│           └── raw/   (taruh bg_video.mp4 di sini)
└── .github/workflows/build-apk.yml
```

## Catatan

- Semua fitur di atas benar-benar berfungsi (tidak ada placeholder `Toast` doang).
- Tidak ada fitur login/registrasi — tombol **MASUK SEKARANG** langsung membuka Dashboard.
- Warna utama: hitam `#0A0A0A`, biru `#2B4CFF`, putih.
