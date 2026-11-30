# XavierStudio™

Aplikasi Android (Kotlin + Jetpack Compose), minSdk 21, targetSdk 36.

## Build APK lewat GitHub
1. Buat repo baru di GitHub, upload seluruh isi folder ini (termasuk folder `.github`).
2. Buka tab **Actions** → workflow **Build XavierStudio** → tunggu selesai.
3. Unduh artifact `XavierStudio-debug-apk` → pasang di HP.

## Untuk Google Play (butuh AAB bertanda tangan)
Tambahkan secrets di Settings → Secrets and variables → Actions:
`KEYSTORE_BASE64` (isi file .jks dalam base64), `KEYSTORE_PASSWORD`, `KEY_ALIAS`, `KEY_PASSWORD`.
Jalankan ulang workflow → artifact `XavierStudio-release` berisi `.aab` + `.apk`.
Isi juga URL kebijakan privasi (lihat PRIVACY.md) dan formulir Data Safety di Play Console.

## Menambah fitur
1. Buat `features/NamaTool.kt` berisi `@Composable fun NamaTool()`.
2. Daftarkan satu baris di `features/Registry.kt` (kategori, judul, minSdk).
