# LifeOS — Personal Life Management System

LifeOS adalah aplikasi Android native untuk mengelola tugas, catatan, kalender,
keuangan, pekerjaan, proyek, pembelajaran, karier, investasi, dan tanggal
penting dalam satu tempat.

Aplikasi berjalan **offline-first**: semua data disimpan di Room dan tetap
tersedia tanpa internet. Sinkronisasi Supabase sudah disiapkan secara skema,
tetapi belum diaktifkan karena kredensial proyek belum dikonfigurasi.

## Fitur

- Dashboard dengan jam real-time, cuaca Open-Meteo, statistik, grafik keuangan,
  produktivitas, agenda, ulang tahun, milestone, dan portofolio saham.
- Tasks: CRUD, status, prioritas, deadline, filter, progress, relasi ke program
  kerja dan proyek.
- Work Management: program, milestone, progress otomatis, tugas terkait.
- Projects: CRUD, filter, link GitHub/demo, jumlah tugas terkait.
- Calendar: kalender bulanan, agenda, hari libur 2026–2027, hitung mundur.
- Birthdays: ulang tahun berulang, usia, hitung mundur, filter kategori.
- Notes: editor multiline dengan autosave, pin, favorit, arsip, tags, pencarian.
- Finance: pemasukan/pengeluaran, filter periode, saldo, grafik 7 hari.
- Learning: track, progress modul, tambah modul cepat.
- Career: lamaran, status seleksi, timeline, link lowongan.
- Investments: holding saham, transaksi BELI/JUAL, harga Yahoo Finance dengan
  cache 60 detik, average price, unrealized/realized P/L, TP/CL. Holding yang
  dihapus bisa diaktifkan kembali dengan ticker yang sama, mulai dari 0.
- Settings: profil lokal, tema terang/gelap/sistem, kota cuaca, notifikasi,
  backup/restore JSON, hapus data, info sistem.
- Supabase: login email/password, sesi aman, sync seluruh modul (catatan, tugas,
  proyek, program kerja, milestone, agenda, ulang tahun, keuangan, learning,
  career, dan investasi), status sync, tombol sync manual, WorkManager periodik.
- Pusat notifikasi + pengingat WorkManager: deadline tugas H-3/H-1/H-0, agenda
  dan interview 24 jam serta 1 jam sebelum, ulang tahun H-7/H-1/H-0.
- Channel notifikasi high-priority dengan suara bawaan Android, getaran,
  pop-up, tap menuju modul terkait, dan tombol tes notifikasi di Settings.
- Light/dark mode, format tanggal Indonesia, mata uang IDR, zona waktu WIB.

## Teknologi

- Kotlin, Jetpack Compose, Material 3
- MVVM, StateFlow, Navigation Compose
- Hilt, Room, DataStore, WorkManager
- OkHttp + kotlinx.serialization
- Open-Meteo (cuaca & geocoding), Yahoo Finance (harga saham)
- Supabase Auth + PostgREST (login & sync); schema + RLS di folder `supabase/`

## Menjalankan

```powershell
.\gradlew.bat :app:assembleDebug
```

APK: `app/build/outputs/apk/debug/app-debug.apk`

Build APK release (R8/minify, ditandatangani dengan debug key untuk testing lokal):

```powershell
.\gradlew.bat :app:assembleRelease
```

APK: `app/build/outputs/apk/release/app-release.apk`

Untuk distribusi nyata, ganti signing config release dengan keystore produksi
sendiri.

Unit test:

```powershell
.\gradlew.bat :app:testDebugUnitTest
```

Install ke emulator/perangkat:

```powershell
adb install -r app/build/outputs/apk/debug/app-debug.apk
```

Persyaratan build: JDK 21 (dikonfigurasi di
`gradle/gradle-daemon-jvm.properties`), Android SDK 37, build-tools 36.0.0.

## Struktur singkat

```
com.lifeos.app/
├── core/          design system, navigasi, util, notifikasi
├── data/          Room, DataStore, remote API, repository
├── domain/        interface repository, kalkulasi use case
├── di/            modul Hilt
└── feature/       dashboard, tasks, notes, work, projects, calendar,
                   birthdays, finance, learning, career, investments,
                   insights, settings, notifications
```

## Catatan

- Harga saham berasal dari sumber gratis tidak resmi dan bisa rate-limit.
  Aplikasi memakai fallback harga beli rata-rata jika harga tidak tersedia.
- Hari libur 2027 dapat berubah sesuai penetapan pemerintah.
- Supabase sync mencakup semua modul data pribadi. Preferensi device,
  notifikasi lokal, cache cuaca/saham, dan hari libur referensi tidak disync.
  Lihat `supabase/README.md` untuk schema, RLS, dan konfigurasi.
- Tidak ada data dummy pada fitur produksi. Hanya hari libur nasional yang
  di-seed sebagai data referensi.
