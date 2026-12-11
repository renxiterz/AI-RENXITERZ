# RENX!TER INFINITY — Android

Starter project Android native menggunakan Kotlin + Jetpack Compose. Aplikasi ini menyediakan UI chat dan koneksi ke endpoint AI yang kompatibel dengan format OpenAI Chat Completions.

## Fitur
- Antarmuka gelap dengan aksen cyan/violet.
- Chat multi-pesan.
- Pengaturan Base URL, model, dan API key.
- Permintaan jaringan melalui OkHttp.
- GitHub Actions untuk menghasilkan APK debug.

## Persyaratan
- Android Studio terbaru yang mendukung Android Gradle Plugin 8.7.x.
- JDK 17.
- Android SDK Platform 35.

## Menjalankan
1. Buka folder ini di Android Studio.
2. Tunggu Gradle Sync.
3. Jalankan aplikasi ke emulator/perangkat Android.
4. Tekan ikon pengaturan.
5. Masukkan Base URL provider, nama model, dan API key.
6. Simpan lalu mulai chat.

Default Base URL: `https://api.openai.com/v1`. Endpoint harus mendukung `POST /chat/completions` dengan skema OpenAI-compatible. Provider lain dapat memakai Base URL dan model masing-masing.

## Build APK lokal
Di Android Studio: **Build > Build Bundle(s) / APK(s) > Build APK(s)**.

Atau dari terminal:
```bash
./gradlew assembleDebug
```
Hasil: `app/build/outputs/apk/debug/app-debug.apk`

## Build lewat GitHub
1. Buat repository GitHub baru.
2. Upload seluruh isi folder project ini ke repository.
3. Buka tab **Actions**.
4. Workflow `Build Android APK` berjalan saat push ke `main` atau dapat dijalankan manual.
5. Unduh artifact `RENXTER-INFINITY-debug-apk` dari halaman run workflow.

## Keamanan API key
Versi ini menyimpan API key pada SharedPreferences lokal untuk prototipe pribadi. Jangan distribusikan APK publik dengan API key milik developer. Untuk rilis publik, buat backend milik sendiri, simpan API key provider di server, tambahkan autentikasi/rate limit, dan ubah aplikasi agar memanggil backend tersebut. Jangan commit API key ke GitHub.

## Batas implementasi saat ini
Ini adalah fondasi aplikasi chat AI, bukan model AI yang dilatih sendiri. Kecerdasan jawaban berasal dari provider/model yang dikonfigurasi. Fitur seperti pembuatan APK oleh agen, upload file, pencarian web, memori cloud, dan eksekusi tool membutuhkan backend dan integrasi tambahan.
