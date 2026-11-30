# Progress Pengembangan PDF Reader

## Identitas

- Nama aplikasi: PDF Reader
- Package name: `com.pdfreader.app`
- Platform: Android native
- Bahasa: Kotlin
- UI: Jetpack Compose dan Material 3
- Mode: offline
- Minimum SDK: API 28
- Compile SDK: API 35
- Target SDK: API 35

## Teknologi dan Lingkungan

- JDK: Eclipse Temurin JDK 21.0.13.1
- Lokasi JDK: `D:\Program Files\java`
- Android SDK: `D:\Android\Sdk`
- Android SDK Platform: API 35
- Android SDK Build Tools: 35.0.0
- Gradle Wrapper: 8.14.8
- Android Gradle Plugin: 8.11.1
- Kotlin Android: 2.0.21
- Kotlin Compose plugin: 2.0.21

## Status Saat Ini

Status keseluruhan: Terhambat.

Module `:app` sudah tersedia dan dapat menghasilkan APK debug. Aplikasi dapat memilih PDF melalui Storage Access Framework, membuka dokumen dengan `PdfRenderer`, menavigasi halaman, dan mengubah zoom dasar.

Konfigurasi signing release kini menggunakan `key.properties` lokal yang diabaikan Git dan keystore `keystore/pdf-reader-release.jks`. APK release bertanda tangan berhasil dibangun dan diverifikasi dengan `apksigner`; R8 dan resource shrinking tetap aktif.

## Tahapan Pengembangan

| Tahap | Status |
|---|---|
| 1. Audit proyek dan konfigurasi | Selesai |
| 2. Memastikan aplikasi dasar berhasil dibuat menjadi APK | Selesai |
| 3. Membuat UI utama PDF Reader | Selesai |
| 4. Membuat pemilihan dan pembacaan PDF | Selesai |
| 5. Membuat navigasi halaman dan zoom | Selesai |
| 6. Membuat bookmark dan penyimpanan halaman terakhir | Selesai |
| 7. Membuat pencarian teks PDF | Selesai |
| 8. Membuat dark mode | Selesai |
| 9. Membuat highlight dan anotasi | Selesai |
| 10. Membuat fitur penggabungan PDF | Selesai |
| 11. Membuat fitur pemisahan PDF | Selesai |
| 12. Membuat ekspor PDF ke gambar | Selesai |
| 13. Optimasi performa dan ukuran APK | Selesai |
| 14. Pengujian Android 9 hingga versi Android terbaru | Terhambat |
| 15. Build APK release dan dokumentasi akhir | Selesai |

## Fitur

Fitur yang tersedia pada tahap ini:

- Membuka PDF melalui Storage Access Framework
- Menampilkan halaman PDF dan nomor halaman aktif
- Menavigasi halaman sebelumnya dan berikutnya
- Mengubah zoom dasar dari 50% hingga 300%
- Menampilkan jumlah halaman dalam format `halaman aktif / jumlah halaman`
- Menampilkan pesan kesalahan saat PDF gagal dibuka
- Menyimpan halaman terakhir yang dibuka untuk setiap URI PDF
- Menambah dan menghapus bookmark halaman
- Menampilkan daftar bookmark dan membuka halaman bookmark
- Mencari teks pada seluruh halaman PDF
- Menavigasi hasil pencarian ke halaman sebelumnya dan berikutnya
- Memilih tema terang, gelap, atau mengikuti sistem
- Menyimpan pilihan tema dan menyesuaikan system bar edge-to-edge
- Membuat highlight dan anotasi pena pada halaman PDF
- Menyimpan overlay anotasi lokal per halaman dan per URI PDF
- Mengurungkan anotasi terakhir pada halaman aktif
- Memilih beberapa PDF dan menyimpan hasil gabungan melalui SAF
- Memilih PDF melalui SAF, menentukan rentang halaman, dan menyimpan PDF hasil pemisahan melalui SAF
- Mengekspor rentang halaman PDF menjadi file PNG terpisah di folder SAF yang dipilih

## Struktur yang Ditemukan

File dan folder saat audit:

```text
build.gradle.kts
settings.gradle.kts
gradlew
gradlew.bat
gradle/wrapper/gradle-wrapper.jar
gradle/wrapper/gradle-wrapper.properties
.gradle/
build/
```

Belum tersedia pada saat audit Tahap 1:

```text
app/
app/build.gradle.kts
app/src/
AndroidManifest.xml
gradle.properties
local.properties
AGENTS.md
PROGRESS.md
```

AGENTS.md dan PROGRESS.md baru dibuat pada audit Tahap 1.

## Dependency

Saat audit Tahap 1, belum ada dependency aplikasi yang terdaftar pada module aplikasi karena module tersebut belum dibuat.

Dependency Gradle plugin root yang ditemukan:

| Dependency/Plugin | Versi | Alasan |
|---|---:|---|
| com.android.application | 8.11.1 | Plugin build Android; belum dikonfigurasi pada module aplikasi |
| org.jetbrains.kotlin.android | 2.0.21 | Dukungan kode Kotlin |
| org.jetbrains.kotlin.plugin.compose | 2.0.21 | Dukungan compiler Compose |

Dependency aplikasi yang ditambahkan pada Tahap 2:

| Dependency/Plugin | Versi | Alasan |
|---|---:|---|
| AndroidX Compose BOM | 2024.09.00 | Menyatukan versi komponen Compose yang kompatibel |
| androidx.activity:activity-compose | 1.9.3 | Entry point Compose untuk ComponentActivity |
| androidx.compose.material3:material3 | Dari BOM | Komponen Material 3 dasar |
| androidx.compose.ui:ui | Dari BOM | Runtime dan komponen UI Compose dasar |
| androidx.compose.ui:ui-tooling-preview | Dari BOM | Dukungan preview Compose |
| androidx.compose.ui:ui-tooling | Dari BOM | Tooling Compose untuk build debug |
| com.tom-roush:pdfbox-android | 2.0.27.0 | Ekstraksi teks, penggabungan, dan pemisahan PDF offline |

## Konfigurasi yang Sudah Benar

- Gradle Wrapper menggunakan Gradle 8.14.8.
- `settings.gradle.kts` memuat module `:app`.
- Repository plugin dan dependency sudah menggunakan Google, Maven Central, dan Gradle Plugin Portal.
- JDK 21 tersedia dan digunakan oleh Gradle.
- Android SDK memiliki platform API 35.
- Android SDK Build Tools 35.0.0 tersedia.
- Konfigurasi Gradle root dapat dijalankan.

## Pemeriksaan dan Build Terakhir

Tanggal: 30 November 2026

- `.\gradlew.bat projects`: berhasil. Gradle mengenali root project `PDFReader` dan module `:app`.
- `.\gradlew.bat build`: berhasil sebagai task Gradle root, tetapi tidak menghasilkan konfigurasi module Android atau APK karena module `app` belum ada.
- Pemeriksaan JDK: Eclipse Temurin JDK 21.0.13.1 terdeteksi.
- Pemeriksaan SDK: `D:\Android\Sdk` ditemukan dan berisi platform API 35 serta Build Tools 35.0.0.
- `.\gradlew.bat assembleDebug`: berhasil pada 30 November 2026.
- APK debug: `app\build\outputs\apk\debug\app-debug.apk` tersedia.
- Ukuran APK debug tahap 2: 24.125.204 byte (sekitar 23,01 MiB).
- Build Tahap 3: `.\gradlew.bat assembleDebug` berhasil pada 30 November 2026.
- Ukuran APK debug Tahap 3: 24.544.924 byte (sekitar 23,41 MiB).
- Build Tahap 3 sempat gagal karena API TopAppBar Material 3 ditandai experimental, lalu diperbaiki dengan opt-in lokal `ExperimentalMaterial3Api`.
- Build Tahap 4: `.\gradlew.bat assembleDebug` berhasil pada 30 November 2026.
- Ukuran APK debug Tahap 4: 24.546.184 byte (sekitar 23,41 MiB).
- Build Tahap 5: `.\gradlew.bat assembleDebug` berhasil pada 30 November 2026.
- Ukuran APK debug Tahap 5: 24.546.980 byte (sekitar 23,41 MiB).
- Build Tahap 6: `.\gradlew.bat assembleDebug` berhasil pada 30 November 2026.
- Ukuran APK debug Tahap 6: 24.548.200 byte (sekitar 23,41 MiB).
- Build Tahap 7: `.\gradlew.bat assembleDebug` berhasil pada 30 November 2026.
- Ukuran APK debug Tahap 7: 42.315.774 byte (sekitar 40,35 MiB).
- Build Tahap 8: `.\gradlew.bat :app:assembleDebug :app:assembleRelease` berhasil pada 30 November 2026.
- APK release unsigned dihasilkan dengan R8 dan resource shrinking aktif: `app\build\outputs\apk\release\app-release-unsigned.apk`.
- Ukuran APK hasil build Tahap 8: Belum diukur; angka 42.315.774 byte di atas adalah pengukuran debug Tahap 7, bukan hasil build terbaru.
- Build Tahap 9: `.\gradlew.bat :app:assembleDebug :app:assembleRelease` berhasil pada 30 November 2026.
- Ukuran APK hasil build Tahap 9: Belum diukur.
- Build Tahap 10: `.\gradlew.bat :app:assembleDebug :app:assembleRelease` berhasil pada 30 November 2026, termasuk minifikasi R8 dan resource shrinking untuk release.
- Ukuran APK hasil build Tahap 10: Belum diukur.
- Build Tahap 11: `.\gradlew.bat :app:assembleDebug :app:assembleRelease` berhasil pada 30 November 2026, termasuk lint vital, R8, dan resource shrinking untuk release.
- Ukuran APK debug Tahap 11: 42.315.774 byte.
- Ukuran APK release unsigned Tahap 11: 8.309.748 byte.
- Pengujian runtime pemisahan PDF pada emulator/perangkat: Belum dilakukan.
- Build Tahap 12: `.\gradlew.bat :app:assembleDebug :app:assembleRelease` berhasil pada 30 November 2026, termasuk lint vital, R8, dan resource shrinking untuk release.
- Ukuran APK debug Tahap 12: 42.315.774 byte.
- Ukuran APK release unsigned Tahap 12: 8.331.228 byte.
- Pengujian runtime ekspor gambar melalui SAF pada emulator/perangkat: Belum dilakukan.
- Build Tahap 13: `.\gradlew.bat :app:assembleDebug :app:assembleRelease` berhasil pada 30 November 2026.
- Ukuran APK debug Tahap 13: 42.315.301 byte.
- Ukuran APK release unsigned Tahap 13: 4.192.291 byte, turun 4.138.937 byte (49,7%) dari Tahap 12.
- Pemeriksaan struktur APK mengonfirmasi lima aset parameter PQC yang dikecualikan tidak ada pada APK debug maupun release.
- Pengujian runtime PDF pada emulator/perangkat: Belum dilakukan.
- `adb devices -l`: tidak menemukan perangkat terhubung.
- Emulator Android: executable `emulator.exe` tidak tersedia dan tidak ada konfigurasi AVD lokal.
- `aapt dump badging` pada release APK mengonfirmasi `sdkVersion: 28`, `targetSdkVersion: 35`, dan ABI `arm64-v8a`, `armeabi-v7a`, `x86`, `x86_64`; ini pemeriksaan metadata, bukan pengujian runtime.
- Build Tahap 15: `.\gradlew.bat :app:assembleRelease` berhasil pada 30 November 2026.
- Release APK final unsigned: 4.192.291 byte. Tidak ada signing config atau keystore release di proyek.
- Build menampilkan peringatan non-blocking bahwa Android SDK XML versi 4 lebih baru dari yang dikenali command-line tools (versi 3); build tetap berhasil.
- Pemeriksaan perangkat/emulator: Belum dilakukan.
- `gradle.properties`: tersedia.
- `local.properties`: tersedia dan menunjuk ke `D:\Android\Sdk`.

## File yang Dibuat atau Diubah pada Tahap 1

### Dibuat

- `AGENTS.md`
- `PROGRESS.md`

### Diubah

- Tidak ada file konfigurasi atau kode aplikasi yang diubah.

## File yang Dibuat atau Diubah pada Tahap 2

### Dibuat

- `app/build.gradle.kts`
- `app/proguard-rules.pro`
- `app/src/main/AndroidManifest.xml`
- `app/src/main/java/com/pdfreader/app/MainActivity.kt`
- `app/src/main/res/values/strings.xml`
- `gradle.properties`
- `local.properties`

### Diubah

- `PROGRESS.md`

## File yang Dibuat atau Diubah pada Tahap 3

### Dibuat

- Tidak ada file baru.

### Diubah

- `app/src/main/java/com/pdfreader/app/MainActivity.kt`
  - Mengubah layar dasar menjadi Scaffold dengan top app bar dan keadaan kosong.
  - Menambahkan teks judul, deskripsi, dan tombol UI "Pilih PDF".
  - Tombol belum terhubung ke SAF karena pemilihan PDF masuk Tahap 4.
- `app/src/main/res/values/strings.xml`
  - Menambahkan teks antarmuka untuk keadaan kosong dan tombol pilihan PDF.
- `PROGRESS.md`
  - Mencatat status Tahap 3, hasil build, ukuran APK, dan rencana Tahap 4.

## File yang Dibuat atau Diubah pada Tahap 4

### Dibuat

- Tidak ada file baru.

### Diubah

- `app/src/main/java/com/pdfreader/app/MainActivity.kt`
  - Menambahkan launcher SAF `OpenDocument` dengan filter MIME `application/pdf`.
  - Mengambil izin baca persistable untuk URI dokumen bila didukung oleh penyedia file.
  - Membuka dokumen melalui `ParcelFileDescriptor` dan `PdfRenderer`.
  - Merender halaman pertama ke Bitmap dengan batas sisi terpanjang 1600 piksel.
  - Menampilkan halaman pertama, jumlah halaman, dan pesan kesalahan.
  - Menutup halaman, renderer, file descriptor, dan bitmap saat dokumen diganti atau Activity dihancurkan.
- `app/src/main/res/values/strings.xml`
  - Menambahkan teks deskripsi halaman PDF dan pesan kesalahan pembukaan dokumen.
- `PROGRESS.md`
  - Memperbarui status Tahap 4, hasil build, ukuran APK, dan rencana tahap berikutnya.

## File yang Dibuat atau Diubah pada Tahap 5

### Dibuat

- Tidak ada file baru.

### Diubah

- `app/src/main/java/com/pdfreader/app/MainActivity.kt`
  - Menambahkan state halaman aktif, jumlah halaman, dan level zoom.
  - Menambahkan pemanggil render untuk halaman sebelumnya dan berikutnya.
  - Mengubah Bitmap saat berpindah halaman dan mengelola recycle resource.
  - Menambahkan kontrol navigasi serta tombol zoom 50% hingga 300%.
  - Menonaktifkan tombol navigasi pada batas awal dan akhir dokumen.
- `app/src/main/res/values/strings.xml`
  - Menambahkan label tombol halaman sebelumnya dan berikutnya.
- `PROGRESS.md`
  - Memperbarui status Tahap 5, hasil build, ukuran APK, dan rencana tahap berikutnya.

## File yang Dibuat atau Diubah pada Tahap 6

### Dibuat

- Tidak ada file baru.

### Diubah

- `app/src/main/java/com/pdfreader/app/MainActivity.kt`
  - Menambahkan penyimpanan halaman terakhir dengan SharedPreferences berdasarkan URI PDF.
  - Memulihkan halaman terakhir saat PDF yang sama dibuka kembali.
  - Menambahkan penyimpanan bookmark per URI dan daftar tombol bookmark.
  - Menambahkan kontrol tambah/hapus bookmark pada halaman aktif.
- `app/src/main/res/values/strings.xml`
  - Menambahkan teks kontrol bookmark dan daftar bookmark.
- `PROGRESS.md`
  - Memperbarui status Tahap 6, hasil build, ukuran APK, dan rencana tahap berikutnya.

## File yang Dibuat atau Diubah pada Tahap 7

### Dibuat

- Tidak ada file baru.

### Diubah

- `app/build.gradle.kts`
  - Menambahkan dependency PDFBox Android untuk ekstraksi teks PDF secara offline.
- `app/src/main/java/com/pdfreader/app/MainActivity.kt`
  - Menambahkan pencarian teks pada seluruh halaman PDF.
  - Menjalankan ekstraksi teks pada executor tunggal agar pencarian tidak memblokir UI.
  - Menambahkan navigasi hasil pencarian ke halaman PDF terkait.
- `app/src/main/res/values/strings.xml`
  - Menambahkan teks UI pencarian, status, dan navigasi hasil.
- `PROGRESS.md`
  - Memperbarui status Tahap 7, dependency, hasil build, ukuran APK, dan rencana tahap berikutnya.

## File yang Dibuat atau Diubah pada Tahap 8

### Diubah

- `app/src/main/java/com/pdfreader/app/MainActivity.kt`
  - Menambahkan pilihan tema terang, gelap, dan mengikuti sistem.
  - Menyimpan pilihan tema melalui SharedPreferences dan menerapkannya ke Compose serta system bar edge-to-edge.
- `app/src/main/res/values/strings.xml`
  - Menambahkan label menu dan pilihan tema.
- `app/proguard-rules.pro`
  - Mengabaikan referensi decoder JPEG 2000 opsional yang tidak disertakan oleh PDFBox Android agar R8 dapat menyelesaikan release minification tanpa menambah dependency.
- `PROGRESS.md`
  - Memperbarui status Tahap 8 dan hasil build debug/release.

## File yang Dibuat atau Diubah pada Tahap 9

### Diubah

- `app/src/main/java/com/pdfreader/app/MainActivity.kt`
  - Menambahkan overlay goresan highlight dan pena yang mengikuti koordinat relatif halaman sehingga tetap sejajar saat zoom.
  - Menyimpan anotasi per halaman dan URI PDF menggunakan SharedPreferences; file PDF asli tidak diubah.
  - Menambahkan kontrol mode anotasi, selesai, dan urungkan anotasi terakhir.
- `app/src/main/res/values/strings.xml`
  - Menambahkan label dan petunjuk anotasi serta pesan pemuatan data anotasi.
- `PROGRESS.md`
  - Memperbarui status Tahap 9 dan hasil build debug/release.

## File yang Dibuat atau Diubah pada Tahap 10

### Diubah

- `app/src/main/java/com/pdfreader/app/MainActivity.kt`
  - Menambahkan pemilihan beberapa PDF melalui SAF dan pemilihan nama/lokasi file hasil melalui `CreateDocument`.
  - Menggabungkan PDF offline dengan `PDFMergerUtility` pada executor latar.
  - Menyalin input ke file sementara di cache dan memakai scratch temp-only PDFBox untuk menghindari memuat seluruh gabungan ke memori.
  - Membersihkan file sementara dan menampilkan status berhasil/gagal.
- `app/src/main/res/values/strings.xml`
  - Menambahkan label, status, dan petunjuk penggabungan; menjelaskan overlay anotasi lokal tidak disertakan.
- `app/proguard-rules.pro`
  - Menambahkan pengecualian R8 untuk referensi opsional PDFBox ke encoder JPEG 2000 yang tidak disertakan.
- `PROGRESS.md`
  - Memperbarui status Tahap 10 dan hasil build debug/release.

## File yang Dibuat atau Diubah pada Tahap 11

### Diubah

- `app/src/main/java/com/pdfreader/app/MainActivity.kt`
  - Menambahkan pemilihan sumber PDF melalui SAF, pemeriksaan jumlah halaman, input halaman awal/akhir, dan pemilihan target hasil melalui SAF.
  - Menyalin sumber sementara ke cache dan menggunakan PDFBox dengan scratch temp-only untuk menulis hanya rentang halaman yang diminta.
  - Menjalankan pemeriksaan dan pemisahan pada executor latar, memvalidasi rentang halaman, menyimpan state yang relevan saat Activity dibuat ulang, serta menghapus file sumber sementara.
- `app/src/main/res/values/strings.xml`
  - Menambahkan label, petunjuk, status, dan pesan kesalahan pemisahan PDF.
- `PROGRESS.md`
  - Mencatat implementasi, hasil build, dan batas pengujian Tahap 11.

### Dependency

- Tidak ada dependency baru; pemisahan menggunakan PDFBox Android 2.0.27.0 yang sudah digunakan oleh fitur pencarian dan penggabungan.

### Validasi Tahap 11

- `.\gradlew.bat :app:assembleDebug :app:assembleRelease`: berhasil pada 30 November 2026.
- Build release melewati kompilasi Kotlin, lint vital, R8, dan packaging.
- Pengujian runtime pemisahan melalui SAF belum dilakukan pada emulator/perangkat.

## File yang Dibuat atau Diubah pada Tahap 12

### Diubah

- `app/src/main/java/com/pdfreader/app/MainActivity.kt`
  - Menambahkan pemilihan PDF dan folder tujuan melalui SAF, input rentang halaman, serta ekspor tiap halaman sebagai file PNG terpisah.
  - Menggunakan `PdfRenderer` pada executor latar dan hanya merender satu bitmap pada satu waktu dengan sisi terpanjang dibatasi 2048 piksel.
  - Menyimpan state rentang/URI saat Activity dibuat ulang serta menampilkan progres, kegagalan, dan hasil ekspor parsial.
- `app/src/main/res/values/strings.xml`
  - Menambahkan label UI, progres, petunjuk, dan pesan kesalahan ekspor PNG.
- `PROGRESS.md`
  - Mencatat perubahan dan validasi Tahap 12 setelah build selesai.

### Dependency

- Tidak ada dependency baru; rendering memakai `PdfRenderer` Android dan penyimpanan memakai SAF.

### Validasi Tahap 12

- `.\gradlew.bat :app:assembleDebug :app:assembleRelease`: berhasil pada 30 November 2026.
- Build release melewati kompilasi Kotlin, lint vital, R8, dan packaging.
- Pengujian runtime ekspor PNG melalui SAF belum dilakukan pada emulator/perangkat.

## File yang Dibuat atau Diubah pada Tahap 13

### Diubah

- `app/build.gradle.kts`
  - Mengecualikan lima file parameter BouncyCastle PQC berukuran besar yang tidak memiliki class pemakai pada hasil R8.
- `PROGRESS.md`
  - Mencatat pengukuran APK sebelum/sesudah, bukti pemeriksaan isi APK, dan batas pengujian runtime.

### Dependency

- Tidak ada perubahan dependency. PDFBox, BouncyCastle untuk fungsi yang digunakan, serta resource CMap PDF tetap disertakan.

### Validasi Tahap 13

- `.\gradlew.bat :app:assembleDebug :app:assembleRelease`: berhasil pada 30 November 2026.
- Build release melewati lint vital, R8, dan packaging.
- Pemeriksaan arsip APK membuktikan kelima file parameter PQC yang dikecualikan tidak dikemas pada kedua varian.
- Tidak ada pengujian runtime pada emulator/perangkat.

## File yang Dibuat atau Diubah pada Tahap 14

### Diubah

- `PROGRESS.md`
  - Mencatat pemeriksaan perangkat/emulator, metadata SDK APK, dan alasan pengujian runtime terhambat.

### Validasi Tahap 14

- `adb devices -l`: berhasil dijalankan, tetapi tidak menampilkan perangkat.
- `D:\Android\Sdk\emulator\emulator.exe`: tidak ditemukan.
- `%USERPROFILE%\.android\avd`: tidak ditemukan.
- Metadata APK release: min SDK 28 dan target SDK 35 terkonfirmasi melalui `aapt dump badging`.
- Pengujian peluncuran dan fitur PDF di Android: belum dapat dilakukan.

## File yang Dibuat atau Diubah pada Tahap 15

### Dibuat

- `README.md`
  - Mendokumentasikan fitur, kebutuhan build, perintah Gradle, lokasi APK release bertanda tangan, serta status pengujian.

### Diubah

- `app/build.gradle.kts`
  - Menambahkan konfigurasi signing release yang membaca properti lokal tanpa menyimpan password di skrip Gradle; konfigurasi debug tidak diubah.
- `PROGRESS.md`
  - Mencatat build release, ukuran APK, hasil verifikasi tanda tangan, dan batas pengujian runtime.

### Validasi Tahap 15

- `.\gradlew.bat :app:assembleRelease`: berhasil pada 30 November 2026.
- Release APK unsigned tersedia di `app\build\outputs\apk\release\app-release-unsigned.apk`, berukuran 4.192.291 byte.
- `aapt dump badging` mengonfirmasi package `com.pdfreader.app`, min SDK 28, dan target SDK 35.
- APK tidak ditandatangani: tidak ada konfigurasi atau keystore release di proyek. Tidak membuat kunci baru atau menggunakan debug key.
- Pengujian runtime tetap terhambat oleh tidak tersedianya perangkat/emulator pada Tahap 14.

### Konfigurasi Signing Release (1 Desember 2026)

- `key.properties` dan `keystore/pdf-reader-release.jks` telah tersedia; isinya tidak ditampilkan atau dicatat.
- `app/build.gradle.kts` membaca `storeFile`, `storePassword`, `keyAlias`, dan `keyPassword` dari `key.properties`. Konfigurasi debug tetap tidak berubah.
- `.\gradlew.bat :app:assembleRelease`: berhasil; R8 minification dan resource shrinking berjalan.
- APK bertanda tangan tersedia di `app\build\outputs\apk\release\app-release.apk`, berukuran 4.200.483 byte.
- `apksigner verify --verbose --print-certs`: verifikasi berhasil dengan APK Signature Scheme v2 dan satu signer.
- `.gitignore` mengabaikan `key.properties`, `keystore/`, `*.jks`, dan `*.keystore`.

## Masalah dan Solusi

### Masalah: Perangkat/emulator belum tersedia untuk pengujian runtime

Status: Terhambat.

Tidak ada perangkat Android terhubung, Android Emulator belum terpasang, dan tidak ada AVD lokal. Pengguna memilih menandai Tahap 14 terhambat untuk sementara.

Solusi berikutnya: hubungkan perangkat Android atau siapkan emulator, lalu jalankan pengujian runtime pada Android 9 dan versi terbaru yang tersedia.

## Keputusan Teknis Penting

- Menyimpan `ParcelFileDescriptor` dan `PdfRenderer` pada Activity agar digunakan dengan aman sepanjang dokumen terbuka.
- Merender satu halaman pada satu waktu dan membatasi sisi terpanjang Bitmap agar tidak memuat seluruh halaman PDF sekaligus.
- Menandai tombol navigasi sebagai disabled pada awal dan akhir dokumen.
- Zoom dasar diimplementasikan dalam rentang 50% hingga 300% tanpa dependency tambahan.
- Menutup halaman, renderer, file descriptor, dan Bitmap saat dokumen diganti atau Activity dihancurkan.
- Penyimpanan halaman terakhir dan bookmark menggunakan SharedPreferences bawaan Android, dipisahkan berdasarkan URI PDF.
- Tidak menambah dependency pada Tahap 6.
- Pencarian teks Tahap 7 menggunakan PDFBox Android 2.0.27.0 karena Android `PdfRenderer` tidak menyediakan ekstraksi teks.
- Pencarian dijalankan pada executor latar sederhana dan hasil dipetakan ke nomor halaman PDF.
- Pencarian dapat menavigasi hasil, tetapi belum menyorot koordinat teks pada halaman.
- Mode tema disimpan lokal dan menggunakan skema Material 3 terang, gelap, atau sesuai pengaturan sistem.
- Release build menggunakan R8/resource shrinking; aturan `-dontwarn` hanya untuk kelas decoder JPEG 2000 opsional yang tidak disertakan.
- Aturan `-dontwarn` juga mencakup encoder JPEG 2000 opsional yang tidak disertakan; tidak menambah library codec.
- Anotasi disimpan sebagai overlay aplikasi, bukan ditanam ke PDF dan tidak mengubah dokumen sumber.
- Koordinat anotasi dinormalisasi terhadap ukuran halaman agar tetap selaras saat tingkat zoom berubah.
- Tidak ada dependency baru untuk Tahap 9.
- Penggabungan PDF memakai `PDFMergerUtility` dari dependency PDFBox yang sudah ada; tidak ada dependency baru.
- Sumber dipilih menggunakan SAF, digabung di background, dan hasil ditulis ke tujuan SAF yang dipilih pengguna.
- PDF sumber disalin sementara ke cache agar PDFBox dapat membaca secara acak; file tersebut dibersihkan sesudah proses.
- Anotasi overlay lokal tidak tertanam pada dokumen sumber dan tidak disertakan dalam hasil gabungan.
- Pemisahan menghasilkan satu PDF berisi rentang halaman berurutan yang dipilih, dengan nomor halaman input mulai dari 1.
- PDF sumber sementara dan scratch PDFBox disimpan di cache, bukan di memori seluruhnya; file sumber sementara dibersihkan sesudah pemeriksaan atau pemisahan.
- Anotasi overlay lokal tidak disertakan dalam PDF hasil pemisahan.
- Ekspor gambar membuat satu file PNG per halaman di folder SAF yang dipilih, dengan nama berurutan dan nomor halaman asli.
- Ekspor memakai `PdfRenderer`, memproses rentang halaman di executor latar, serta me-recycle bitmap setiap halaman sebelum melanjutkan.
- Sisi terpanjang gambar ekspor dibatasi 2048 piksel untuk menahan penggunaan memori; anotasi overlay lokal tidak disertakan.
- Lima resource `org/bouncycastle/pqc/crypto` untuk Picnic dan SIKE hanya menyediakan tabel parameter algoritme PQC; class terkait tidak dipakai dan dihapus oleh R8, sehingga file resource spesifik tersebut dikecualikan dari packaging.
- Tidak mengecualikan class BouncyCastle, resource font/CMap PDFBox, atau dependency PDFBox yang masih diperlukan fitur aplikasi.
- Tetap menggunakan PdfRenderer bawaan Android untuk tahap pembacaan PDF.
- Tetap menggunakan SAF untuk membuka dan menyimpan dokumen.
- Tidak menambah library PDF pada Tahap 1.
- Tidak mengubah versi SDK atau package name.
- Tidak mengimplementasikan fitur aplikasi sampai audit dan dokumentasi Tahap 1 selesai.

## Rencana Lanjutan

Tahap 15 selesai. Tahap 14 tetap terhambat sampai target pengujian tersedia. Setelah tersedia:

1. Uji instalasi, peluncuran, pembukaan PDF, navigasi, pencarian, anotasi, merge/split, serta ekspor PNG pada Android 9 dan versi terbaru yang tersedia.
2. Jika perubahan diperlukan setelah pengujian, buat ulang release APK dan perbarui dokumentasi.

## Riwayat Perubahan

| Tanggal | Perubahan | Status |
|---|---|---|
| 30 November 2026 | Audit root project, Gradle Wrapper, JDK, Android SDK, struktur folder, dan kemampuan task Gradle. | Selesai |
| 30 November 2026 | Membuat `AGENTS.md` berdasarkan kondisi proyek aktual. | Selesai |
| 30 November 2026 | Membuat `PROGRESS.md` dan mencatat bahwa belum ada module aplikasi maupun APK. | Selesai |
| 30 November 2026 | Membuat module `app`, layar Compose dasar, konfigurasi SDK/Compose, dan menghasilkan APK debug. | Selesai |
| 30 November 2026 | Membuat UI utama Tahap 3 dengan top app bar, keadaan kosong, dan tombol pilihan PDF tanpa implementasi pembacaan PDF. | Selesai |
| 30 November 2026 | Menambahkan navigasi halaman sebelumnya/berikutnya dan zoom dasar pada Tahap 5. | Selesai |
| 30 November 2026 | Menambahkan SAF, PdfRenderer, rendering halaman pertama, penanganan resource, dan pesan kesalahan pada Tahap 4. | Selesai |
| 30 November 2026 | Menambahkan penyimpanan halaman terakhir dan bookmark per URI PDF pada Tahap 6. | Selesai |
| 30 November 2026 | Menambahkan ekstraksi teks PDFBox dan pencarian teks seluruh halaman pada Tahap 7. | Selesai |
| 30 November 2026 | Menambahkan tema terang/gelap/sistem, persistensi pilihan, dan memperbaiki aturan R8 agar APK release dapat dibuat. | Selesai |
| 30 November 2026 | Menambahkan overlay highlight dan pena lokal per halaman, kontrol urungkan, lalu memverifikasi build debug dan release Tahap 9. | Selesai |
| 30 November 2026 | Menambahkan penggabungan beberapa PDF melalui SAF, pemrosesan latar dan file sementara, lalu memverifikasi build debug dan release Tahap 10. | Selesai |
| 30 November 2026 | Menambahkan ekspor rentang halaman PDF menjadi file PNG di folder SAF dan memverifikasi build debug serta release Tahap 12. | Selesai |
| 30 November 2026 | Menambahkan pemisahan rentang halaman PDF melalui SAF dan memverifikasi build debug serta release Tahap 11. | Selesai |
| 30 November 2026 | Mengecualikan lima aset parameter PQC yang tidak digunakan dan memverifikasi penurunan ukuran APK release 49,7%. | Selesai |
| 30 November 2026 | Memeriksa target pengujian Tahap 14; perangkat/emulator tidak tersedia sehingga runtime testing terhambat. | Terhambat |
| 30 November 2026 | Membuat dokumentasi proyek dan menghasilkan release APK final unsigned; runtime testing Android tetap tertunda. | Selesai |
| 1 Desember 2026 | Membuat `.gitignore` untuk mengabaikan folder keystore dan file `*.jks`/`*.keystore`. | Selesai |
| 1 Desember 2026 | Melengkapi `.gitignore` untuk konfigurasi lokal/signing, cache dan hasil build Android, serta file IDE dan sistem operasi. | Selesai |
| 1 Desember 2026 | Mengonfigurasi signing release dari `key.properties`, membangun APK bertanda tangan, dan memverifikasinya dengan `apksigner`; debug signing tidak diubah. | Selesai |
