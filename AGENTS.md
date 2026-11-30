# Pedoman Permanen Agent - PDF Reader

## Identitas dan Lingkup

- Nama aplikasi: PDF Reader
- Package name: `com.pdfreader.app`
- Platform: Android native
- Bahasa: Kotlin
- UI: Jetpack Compose dan Material 3
- Mode: offline sepenuhnya
- Lokasi proyek: `D:\koding\pdf-reader`
- Editor utama: VS Code
- Minimum SDK: API 28 (Android 9)
- Target SDK: API 35
- Compile SDK: API 35

## Lingkungan Pengembangan

- JDK aktif: Eclipse Temurin JDK 21.0.13.1
- Android SDK: `D:\Android\Sdk`
- Build Tools terpasang: Android SDK Build Tools 35.0.0
- Android Platform terpasang: android-35
- Gradle Wrapper: 8.14.8
- Android Gradle Plugin: 8.11.1
- Kotlin: 2.0.21
- Compose Compiler: Kotlin plugin Compose 2.0.21

Proyek harus dapat dikerjakan melalui VS Code dan terminal. Jangan mengandalkan Android Studio untuk proses build atau pengembangan.

## Arsitektur dan Teknologi

- Gunakan Kotlin dan Jetpack Compose.
- Gunakan `PdfRenderer` bawaan Android untuk rendering PDF.
- Gunakan Storage Access Framework untuk membuka dan menyimpan dokumen.
- Hindari permission penyimpanan luas jika tidak diperlukan.
- Gunakan fitur Android bawaan sebelum menambah dependency.
- Aktifkan R8 dan resource shrinking untuk build release.
- Jangan memuat seluruh halaman PDF ke memori sekaligus.
- Kelola Bitmap dan siklus hidup renderer secara efisien.

Fitur dan file dibangun secara bertahap. Jangan mengubah seluruh proyek sekaligus.

## Prinsip Kode

1. Buat kode ringan, ringkas, sederhana, dan mudah dibaca oleh pemula.
2. Hindari overengineering dan abstraction yang tidak memiliki kebutuhan nyata.
3. Jangan membuat class, interface, repository, service, manager, helper, atau layer tambahan jika fungsi biasa sudah cukup.
4. Pisahkan file hanya jika kompleksitas membuatnya diperlukan.
5. Hindari duplikasi dan kode yang tidak digunakan.
6. Hindari komentar yang menjelaskan kode yang sudah jelas.
7. Prioritaskan keamanan, stabilitas, keterbacaan, performa, dan kompatibilitas.
8. Jangan menambahkan dependency eksternal tanpa alasan teknis yang kuat.
9. Bila library tambahan diperlukan, pilih yang paling ringan dan stabil serta catat alasannya.

## Dependency

- Tambahkan dependency hanya untuk kebutuhan fitur yang terverifikasi.
- Hindari library yang menyediakan fungsi Android bawaan.
- Gunakan versi yang kompatibel dengan compileSdk, AGP, Kotlin, dan minimum SDK.
- Setelah menambah dependency, dokumentasikan nama, versi, kegunaan, dan alasan di `PROGRESS.md`.
- Jangan menambah dependency hanya untuk kemudahan pengembangan sementara.

## Optimasi APK dan Performa

- Aktifkan R8 untuk release.
- Aktifkan resource shrinking untuk release.
- Hindari resource, kode, library, dan file aset yang tidak digunakan.
- Jangan menyimpan seluruh file atau halaman PDF sementara secara berlebihan.
- Batasi render halaman pada ukuran viewport yang diperlukan.
- Lepaskan Bitmap dan resource halaman yang tidak lagi digunakan.
- Jangan membuat proses latar atau jaringan jika tidak diperlukan.
- Aplikasi harus sepenuhnya offline dan tidak boleh memakai iklan, analytics, atau cloud.

## Kompatibilitas dan Keamanan File

- Dukungan minimum adalah Android 9 (API 28).
- Periksa perilaku Storage Access Framework pada Android 10 ke atas.
- Jangan meminta akses penyimpanan luas jika akses dokumen berbasis SAF sudah mencukupi.
- Jangan mengubah package name tanpa persetujuan.
- Jangan mengubah SDK minimum atau target SDK tanpa alasan teknis.
- Jaga URI dokumen, gunakan batasan akses sementara bila relevan, dan hindari penyimpanan salinan yang tidak perlu.
- Tutup `ParcelFileDescriptor`, stream, dan resource PDF setelah digunakan.
- Jangan log isi PDF, path pribadi, atau informasi sensitif.

## Audit dan Perubahan File

1. Periksa struktur dan kode yang sudah ada sebelum mengubah proyek.
2. Baca `AGENTS.md` dan `PROGRESS.md` sebelum memulai pekerjaan.
3. Jangan membuat ulang proyek dari awal.
4. Jangan menghapus konfigurasi yang berhasil hanya untuk menggantinya.
5. Jangan mengubah file yang tidak berkaitan dengan tahap aktif.
6. Kerjakan satu tahap pada satu waktu dan tunggu persetujuan bila instruksi meminta itu.
7. Catat file dibuat atau diubah beserta dampaknya di `PROGRESS.md`.
8. Jangan menghapus riwayat perubahan sebelumnya.

## Pengujian dan Build

- Jalankan command Gradle paling kecil yang menguji perubahan.
- Jangan menyatakan build, APK, atau pengujian berhasil tanpa bukti output.
- Jangan mengarang hasil build atau pengujian.
- Untuk perubahan Android, jalankan build yang relevan dan pemeriksaan struktur APK bila tersedia.
- Jika emulator atau perangkat fisik diperlukan, catat batas pengujian dengan jelas.
- Laporkan kegagalan beserta penyebab dan solusi yang sudah diperiksa.

## Keharusan Membaca dan Memperbarui PROGRESS.md

Setiap agent wajib membaca `PROGRESS.md` sebelum bekerja. Setelah perubahan penting atau penyelesaian tahap, agent wajib memperbarui `PROGRESS.md` dengan status faktual, file yang berubah, dependency, hasil build, hasil pengujian, masalah, dan rencana berikutnya.

## Status Tahap

Gunakan hanya status berikut:

- Belum Dimulai
- Sedang Dikerjakan
- Selesai
- Terhambat
