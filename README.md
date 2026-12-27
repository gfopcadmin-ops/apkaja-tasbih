# Tasbih Digital Offline — APK Aja

Penghitung dzikir (tasbih digital) untuk Android yang bekerja **100% offline**: tanpa iklan, tanpa pelacakan, tanpa izin apa pun. Dibuat dan dirawat oleh [APK Aja](https://apkaja.com/apk/tasbih/).

## Fitur

- Hitungan besar dan jelas untuk dzikir: **Subhanallah, Alhamdulillah, Allahu Akbar**, atau mode Bebas.
- Target putaran: **33 / 99 / 300 / 1000 / ∞ (tanpa batas)**, dengan penghitung putaran selesai.
- Tombol **+**, **−**, ketuk area angka untuk menambah, dan **Reset** dengan konfirmasi.
- **Getaran halus** setiap ketukan dan getaran berbeda saat target tercapai (tanpa izin VIBRATE).
- Layar tetap menyala selama berdzikir; hitungan tersimpan otomatis di perangkat.
- **Tanpa izin** (tidak ada `uses-permission` di manifest), tanpa akses internet, ukuran APK ±60 KB.
- Tema gelap ramah malam.

## Unduh

APK resmi hanya dirilis lewat **GitHub Releases** repositori ini:

- [Rilis terbaru](../../releases/latest) — `apkaja-tasbih-1.0.0.apk` + `.sha256`
- Halaman informasi & tautan: https://apkaja.com/apk/tasbih/

Verifikasi file setelah diunduh:

```bash
sha256sum apkaja-tasbih-1.0.0.apk
```

Bandingkan dengan isi `apkaja-tasbih-1.0.0.apk.sha256` di halaman rilis.

## Kompatibilitas

| | |
|---|---|
| Paket | `com.apkaja.tasbih` |
| Versi | 1.0.0 (versionCode 1) |
| Android minimal | 7.0 (API 24) |
| Target SDK | 35 (Android 15) |
| Lisensi | MIT |
| Izin | tidak ada |
| Ukuran APK | ±60 KB |

## Privasi

Semua data (hitungan, putaran, target, pilihan dzikir) disimpan lokal memakai `SharedPreferences`. Aplikasi tidak memiliki izin internet dan tidak mengirim data ke mana pun.

## Struktur proyek

```
AndroidManifest.xml          manifest (tanpa izin)
app.json                     metadata build (versionCode/versionName/minSdk/targetSdk)
res/values/strings.xml       nama aplikasi
res/mipmap-*/ic_launcher.png ikon peluncur
src/com/apkaja/tasbih/MainActivity.java
```

Aplikasi ini sengaja ditulis dengan **Java 8 murni + Android framework** (tanpa AndroidX, tanpa Gradle) agar mudah diaudit dan APK-nya kecil. UI disusun secara programatik di `MainActivity.java`.

## Cara build

Prasyarat: JDK 17, Android SDK build-tools 35.0.0 + platform `android-35`. Skrip yang dipakai APK Aja ada di `tools/build_apk.py` (aapt2 → javac → d8 → zipalign → apksigner):

```bash
python build_apk.py path/ke/proyek-ini
# hasil: dist/tasbih-1.0.0.apk + dist/tasbih-1.0.0.apk.sha256
```

APK publik ditandatangani dengan kunci rilis APK Aja (bukan kunci debug). Jika kamu build sendiri, tanda tangan akan berbeda sehingga harus uninstall dulu sebelum memasang build lain.

## English

**Tasbih Digital Offline** is a tiny, zero-permission, offline Android dhikr counter (33/99/300/1000/unlimited), with haptic feedback, auto-saved state and a keep-screen-on option. No ads, no network, no tracking. Source: MIT. Official APKs are attached to GitHub Releases only.

## Lisensi

[MIT](LICENSE) © 2026 APK Aja (apkaja.com)