<p align="center"><img src="docs/images/icon.svg" width="112" height="112" alt="Ikon LocalRun Pocket: huruf P dari kaca dengan segitiga play"></p>

<h1 align="center">LocalRun Pocket</h1>

<p align="center"><b>Program Windows di HP Android, dengan desktop kaca.</b><br>
Tanpa root, tanpa cloud, tanpa PC. Berbasis <a href="https://github.com/everettjf/PocketNT">PocketNT</a>.</p>

<p align="center"><a href="https://github.com/localrunpocket/localrun-pocket/releases/latest">Unduh</a> · <a href="https://localrun.io">localrun.io</a> · <a href="https://buymeacoffee.com/localrun">Traktir kopi</a> · <a href="README.md">English</a></p>

![Menu Start LocalRun Pocket di HP](docs/images/start.jpg)

LocalRun Pocket menjalankan program `.exe` asli di HP Android arm64. Program ARM64 berjalan langsung di prosesor HP. Program x64 dan 32-bit lewat penerjemah
bawaan Windows 11 untuk Arm. Tidak ada mesin virtual dan tidak ada komputer jarak jauh.

## Berbasis PocketNT

Bagian yang membuat programnya berjalan adalah **[PocketNT](https://github.com/everettjf/PocketNT)**, kernel NT mode pengguna karya para pembuatnya, berlisensi GPL-3.0. LocalRun Pocket adalah
versi ubahan dari PocketNT 0.3.1, dibuat Desember 2026. Proyek ini berdiri sendiri: pembuat PocketNT tidak membuat, memeriksa, atau mendukungnya. Laporkan masalah
[di sini](https://github.com/localrunpocket/localrun-pocket/issues/new/choose), bukan kepada mereka.

## Yang dibutuhkan

- **HP arm64 dengan Android 10 atau lebih baru**, dan ruang kosong sekitar **14 GB**.
- **RAM 6 GB atau lebih, disarankan 8 GB.** Kami mengujinya di HP 12 GB, termasuk dengan RAM yang dibatasi, belum di HP yang lebih kecil.
- **Lisensi Windows 11**. Aplikasi ini tidak berisi berkas Windows. Windows diunduh dari server Microsoft setelah kamu menyetujui ketentuan Microsoft.

## Cara memasang

1. Unduh APK dari [halaman rilis](https://github.com/localrunpocket/localrun-pocket/releases/latest) lalu buka di HP.
2. Pilih bahasa Windows dan setujui ketentuan Microsoft.
3. Ketuk *Download and install*. Unduhannya 6,4 GB, jadi pakai Wi-Fi. Unduhan yang terputus akan dilanjutkan.

Android bisa memberi peringatan karena aplikasi ini bukan dari Google Play. Android versi baru juga bisa meminta langkah tambahan untuk aplikasi dari pembuat yang belum
[diverifikasi Google](https://developer.android.com/developer-verification). Setiap rilis mencantumkan SHA-256 APK untuk dicocokkan.

## Soal keamanan

Program berjalan dengan hak aplikasi Android ini saja. Di dalamnya, batas keamanan milik Windows **tidak** ditegakkan, jadi sandbox browser melindungi lebih sedikit
daripada di Windows asli. Jangan buka berkas yang tidak kamu percaya, dan pikir dua kali sebelum masuk ke akun penting di sana. Selengkapnya di [SECURITY.md](SECURITY.md).

## Dukung proyek ini

LocalRun Pocket gratis. Kalau bermanfaat, kamu bisa [mentraktir kopi](https://buymeacoffee.com/localrun). Dukungan itu untuk LocalRun Pocket, bukan untuk PocketNT atau para pembuatnya.

## Kontak

contact@localrun.io. Untuk masalah pada aplikasi, lebih baik [buat laporan di sini](https://github.com/localrunpocket/localrun-pocket/issues/new/choose).

## Lisensi

[GPL-3.0](LICENSE), dengan [ketentuan tambahan](ADDITIONAL-TERMS.md) PocketNT soal nama dan ikonnya. Tanpa jaminan.

LocalRun Pocket tidak terkait dengan Microsoft atau Google. Windows adalah merek Microsoft, Android merek Google.
