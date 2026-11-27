# PRODUCT REQUIREMENTS DOCUMENT (PRD)

# LifeOS --- Personal Life Management System

**Versi:** 1.0.0\
**Platform:** Android Native\
**Status:** Planned\
**Tipe Aplikasi:** Personal Productivity & Life Management\
**Mode Pengguna:** Single User (Personal Owner)

------------------------------------------------------------------------

# 1. Project Overview

## 1.1 Deskripsi

LifeOS adalah aplikasi Android personal life management yang berfungsi
sebagai pusat pengelolaan kehidupan sehari-hari.

Aplikasi ini dirancang untuk membantu pengguna mengelola aktivitas,
pekerjaan, proyek pribadi, catatan, keuangan, pembelajaran, karier,
investasi, serta berbagai informasi penting dalam satu aplikasi
terintegrasi.

LifeOS bukan hanya aplikasi pencatat, tetapi merupakan Personal
Operating System yang menghubungkan berbagai aspek kehidupan pengguna.

## 1.2 Tujuan

1.  Menyatukan seluruh aktivitas pribadi dalam satu aplikasi.
2.  Membantu pengguna mengelola waktu dan produktivitas.
3.  Menyediakan tempat penyimpanan catatan dan informasi pribadi.
4.  Memantau perkembangan pekerjaan dan proyek.
5.  Mengelola keuangan pribadi.
6.  Memantau perkembangan pembelajaran dan karier.
7.  Menyediakan ringkasan aktivitas melalui dashboard.
8.  Mendukung penggunaan offline dan sinkronisasi cloud.

## 1.3 Target Pengguna

Aplikasi ditujukan untuk penggunaan pribadi oleh satu pemilik akun.

Tidak membutuhkan sistem organisasi, multi-tenant, maupun pengelolaan
banyak pengguna.

------------------------------------------------------------------------

# 2. Technology Stack

## 2.1 Android Application

  Teknologi                Fungsi
  ------------------------ ----------------------------
  Kotlin                   Bahasa pemrograman utama
  Jetpack Compose          UI Android
  Material 3               Design system
  MVVM                     Arsitektur aplikasi
  Navigation Compose       Navigasi
  Kotlin Coroutines        Asynchronous processing
  StateFlow                State management
  Hilt                     Dependency injection
  Room                     Local database
  DataStore                Penyimpanan preferensi
  WorkManager              Background synchronization
  Retrofit / Ktor Client   Integrasi API eksternal

## 2.2 Backend

  Teknologi            Fungsi
  -------------------- ----------------------------------
  Supabase             Backend as a Service
  PostgreSQL           Database utama cloud
  Supabase Auth        Autentikasi
  Supabase Storage     Penyimpanan file jika diperlukan
  Supabase Realtime    Sinkronisasi perubahan data
  Row Level Security   Perlindungan akses database
  Edge Functions       Logika backend khusus

## 2.3 Deployment

-   Supabase Free sebagai backend awal.
-   Vercel opsional untuk layanan web atau API pendukung.
-   GitHub untuk version control.
-   Android APK untuk pengujian dan distribusi awal.

**Catatan:** Vercel bukan tempat menjalankan database PostgreSQL.
Database tetap dikelola oleh Supabase.

------------------------------------------------------------------------

# 3. Application Architecture

## 3.1 Arsitektur Utama

LifeOS menggunakan pendekatan Offline-First.

Data utama dapat diakses melalui Room tanpa harus selalu terhubung ke
internet.

Supabase digunakan untuk menyimpan data cloud dan sinkronisasi
antarperangkat jika dibutuhkan.

Alur:

1.  Pengguna melakukan aktivitas di aplikasi.
2.  Perubahan disimpan ke Room.
3.  Aplikasi menandai data yang belum disinkronkan.
4.  WorkManager menjalankan proses sinkronisasi ketika koneksi tersedia.
5.  Data dikirim ke Supabase.
6.  Data dari cloud dapat diperbarui kembali ke Room.

## 3.2 Struktur Arsitektur

**Presentation Layer** - Jetpack Compose - ViewModel - UI State

**Domain Layer** - Use Cases - Repository Interfaces - Business Rules

**Data Layer** - Room Database - Supabase Client - Repository
Implementations - Synchronization Manager - Remote Data Sources

## 3.3 Aturan Sinkronisasi

-   Perubahan lokal harus tetap tersimpan meskipun offline.
-   Data yang belum tersinkronisasi harus memiliki status pending.
-   Sinkronisasi tidak boleh membuat duplikasi data.
-   Gunakan UUID sebagai primary key.
-   Gunakan updated_at untuk mengetahui perubahan terakhir.
-   Gunakan soft delete atau deletion marker agar penghapusan ikut
    tersinkronisasi.
-   Jika terjadi konflik, tampilkan atau terapkan aturan resolusi
    konflik yang konsisten.
-   Jangan menghapus data lokal sebelum perubahan berhasil disinkronkan.

------------------------------------------------------------------------

# 4. Main Navigation

Aplikasi memiliki lima navigasi utama:

1.  Home
2.  Notes
3.  Calendar
4.  Insights
5.  Settings

Navigasi tambahan dapat diakses melalui drawer atau menu pada dashboard.

Seluruh modul harus mudah diakses tanpa membuat navigasi terlalu padat.

------------------------------------------------------------------------

# 5. Functional Requirements

## 5.1 Dashboard

**Route konseptual:** Home

Dashboard menjadi pusat ringkasan seluruh aktivitas pengguna.

### Hero Section

-   Sapaan personal berdasarkan waktu.
-   Avatar pengguna.
-   Jam digital real-time.
-   Tanggal hari ini.
-   Widget cuaca real-time.
-   Lokasi cuaca default Purwokerto.
-   Pengguna dapat mengganti kota.

Cuaca menggunakan Open-Meteo.

Informasi: - Suhu. - Feels like jika tersedia. - Kelembapan. - Kecepatan
angin. - Kondisi cuaca.

### Statistics Cards

-   Jumlah tugas aktif.
-   Program kerja aktif.
-   Tanggal penting terdekat.
-   Track pembelajaran.
-   Progress produktivitas.

### Finance Overview

-   Total pemasukan.
-   Total pengeluaran.
-   Saldo bersih.
-   Grafik pemasukan dan pengeluaran tujuh hari terakhir.

### Productivity Charts

-   Grafik tugas dibuat dan diselesaikan per hari.
-   Donut chart distribusi tugas berdasarkan kategori, prioritas, atau
    status.

### Dashboard Widgets

-   Tasks.
-   Work Management.
-   Important Dates.
-   Finance.
-   Agenda.
-   Learning.
-   Investments.

### Widget Tambahan

-   Tiga agenda terdekat.
-   Ulang tahun terdekat.
-   Progress milestone.
-   Total nilai portofolio saham.
-   Untung/rugi investasi.
-   Top tiga saham.

### UX

-   Widget dapat dikembangkan secara bertahap.
-   Empty state saat belum memiliki data.
-   Loading state.
-   Error state.
-   Data harus berasal dari database, bukan dummy.

------------------------------------------------------------------------

## 5.2 Tasks & Productivity

**Route konseptual:** Tasks

Mengelola seluruh tugas pribadi.

### CRUD

-   Tambah tugas.
-   Edit tugas.
-   Hapus tugas dengan konfirmasi.
-   Tandai selesai/belum selesai.

### Data Tugas

-   Judul.
-   Deskripsi opsional.
-   Kategori.
-   Prioritas.
-   Deadline.
-   Status.
-   Tanggal dibuat.
-   Tanggal diperbarui.

### Status

-   TODO.
-   IN_PROGRESS.
-   COMPLETED.
-   CANCELLED.

### Prioritas

-   LOW.
-   MEDIUM.
-   HIGH.
-   URGENT.

### Fitur Tambahan

-   Pencarian berdasarkan judul.
-   Filter kategori.
-   Filter status.
-   Filter prioritas.
-   Pengurutan deadline.
-   Progress persentase tugas selesai.
-   Tampilan tugas aktif dan selesai.
-   Kaitkan tugas ke Work Management.
-   Kaitkan tugas ke Projects.

------------------------------------------------------------------------

## 5.3 Work Management

**Route konseptual:** Work

Mengelola pekerjaan, magang, freelance, organisasi, dan aktivitas
profesional.

### CRUD Program

Data: - Nama program. - Jenis. - Organisasi. - Deskripsi. - Status. -
Tanggal mulai. - Tanggal selesai. - Target hasil. - Catatan.

### Jenis

-   INTERNSHIP.
-   FULL_TIME.
-   PART_TIME.
-   FREELANCE.
-   ORGANIZATION.
-   OTHER.

### Status

-   PLANNED.
-   ACTIVE.
-   ON_HOLD.
-   COMPLETED.
-   CANCELLED.

### Milestone

-   Tambah milestone.
-   Edit milestone.
-   Hapus milestone.
-   Tandai milestone selesai.
-   Deadline setiap milestone.
-   Deskripsi tahapan.

### Progress

Progress dihitung otomatis:

`Milestone selesai / Total milestone x 100%`

### Integrasi

-   Menampilkan tugas yang terkait dengan program.
-   Dashboard menampilkan program aktif.
-   Progress program berubah ketika milestone diselesaikan.

------------------------------------------------------------------------

## 5.4 Projects

**Route konseptual:** Projects

Mengelola proyek pribadi dan portofolio.

### Data Proyek

-   Nama proyek.
-   Deskripsi.
-   Kategori.
-   Status.
-   Prioritas.
-   Tanggal mulai.
-   Target penyelesaian.
-   GitHub URL.
-   Demo URL.

### Status

-   PLANNED.
-   IN_PROGRESS.
-   ON_HOLD.
-   COMPLETED.
-   ARCHIVED.

### Prioritas

-   LOW.
-   MEDIUM.
-   HIGH.
-   URGENT.

### Fitur

-   Tambah proyek.
-   Edit proyek.
-   Hapus proyek.
-   Pencarian nama dan deskripsi.
-   Filter kategori.
-   Filter status.
-   Badge status dan prioritas.
-   Membuka GitHub dan demo melalui browser.
-   Menghubungkan Tasks dengan Projects.

------------------------------------------------------------------------

## 5.5 Calendar & Events

**Route konseptual:** Calendar

Mengelola jadwal dan agenda pribadi.

### Kalender

-   Tampilan kalender bulanan.
-   Navigasi bulan sebelumnya dan berikutnya.
-   Highlight hari ini.
-   Indikator event berdasarkan kategori.
-   Klik tanggal untuk melihat kegiatan.

### CRUD Agenda

Data: - Judul. - Kategori. - Lokasi atau link. - Waktu mulai. - Waktu
selesai. - Catatan.

### Kategori

-   GENERAL.
-   WORK.
-   MEETING.
-   INTERVIEW.
-   LEARNING.
-   PERSONAL.

### Agenda

-   Agenda mendatang.
-   Agenda yang sudah lewat.
-   Toggle tampilkan semua.
-   Edit dan hapus agenda.

### Hari Libur

-   Hari libur nasional Indonesia.
-   Hari besar tahun 2026--2027 sebagai data awal.
-   Hitung mundur.
-   Kategori hari besar.
-   Badge Hari Ini.

Zona waktu utama: Asia/Jakarta (WIB).

------------------------------------------------------------------------

## 5.6 Birthdays & Important Dates

**Route konseptual:** Birthdays

Mencatat ulang tahun dan tanggal penting.

### Data

-   Nama.
-   Hubungan atau kategori.
-   Tanggal.
-   Bulan.
-   Tahun lahir opsional.
-   Catatan.

### Kategori

-   KELUARGA.
-   TEMAN.
-   PASANGAN.
-   PENTING.
-   LAINNYA.

### Fitur

-   Tambah.
-   Edit.
-   Hapus.
-   Pencarian.
-   Filter kategori.
-   Pengurutan berdasarkan tanggal terdekat.
-   Hitung mundur otomatis.
-   Deteksi ulang tahun berulang setiap tahun.
-   Kalkulasi usia jika tahun lahir tersedia.

------------------------------------------------------------------------

## 5.7 Notes

**Route konseptual:** Notes

Modul utama untuk menyimpan ide, informasi, dan catatan pribadi.

### CRUD

-   Tambah catatan.
-   Edit catatan.
-   Hapus catatan.
-   Pin catatan.
-   Favorit.
-   Arsip.

### Data Catatan

-   Judul.
-   Isi.
-   Kategori.
-   Tags.
-   Tanggal dibuat.
-   Tanggal diperbarui.

### Fitur

-   Tag berupa array.
-   Pencarian judul.
-   Pencarian isi.
-   Pencarian tag.
-   Filter kategori.
-   Pengurutan berdasarkan tanggal.
-   Pin catatan penting.
-   Tampilan catatan terbaru.
-   Mendukung teks panjang.
-   Penyimpanan otomatis atau mekanisme draft yang aman.

### Editor

-   Tampilan editor nyaman untuk menulis.
-   Mendukung paragraf dan multiline.
-   Mendukung checklist jika memungkinkan.
-   Draft tidak boleh hilang ketika aplikasi tertutup secara tidak
    sengaja.

Catatan disimpan sebagai teks. Upload gambar dan video bukan prioritas
versi pertama.

------------------------------------------------------------------------

## 5.8 Personal Finance

**Route konseptual:** Finance

Mengelola pemasukan dan pengeluaran pribadi.

### CRUD Transaksi

Data: - Tipe transaksi. - Nominal. - Kategori. - Deskripsi. - Tanggal
transaksi.

### Tipe

-   INCOME.
-   EXPENSE.

### Fitur

-   Tambah transaksi.
-   Edit transaksi.
-   Hapus transaksi.
-   Pencarian deskripsi dan kategori.
-   Filter kategori.
-   Filter periode.
-   Total pemasukan.
-   Total pengeluaran.
-   Saldo bersih.
-   Grafik keuangan.
-   Sinkronisasi ringkasan ke dashboard.

### Perhitungan

Saldo bersih = Total pemasukan - Total pengeluaran.

### Format

-   Mata uang IDR.
-   Nominal disimpan menggunakan tipe numerik presisi, bukan floating
    point.

### Pengembangan Berikutnya

-   Budget bulanan.
-   Savings Goal.
-   Progress target tabungan.
-   Notifikasi batas anggaran.

------------------------------------------------------------------------

## 5.9 Learning Tracks

**Route konseptual:** Learning

Mengelola perjalanan pembelajaran.

### Data

-   Judul track.
-   Topik.
-   Total modul.
-   Modul selesai.
-   Catatan.

### Fitur

-   Tambah track.
-   Edit track.
-   Hapus track.
-   Tombol +1 modul.
-   Progress setiap track.
-   Overall progress seluruh track.

### Perhitungan

Progress = Modul selesai / Total modul x 100%.

### Pengembangan Berikutnya

-   Learning Resources.
-   Daftar materi.
-   Sesi belajar.
-   Riwayat pembelajaran.

------------------------------------------------------------------------

## 5.10 Career Tracker

**Route konseptual:** Career

Mengelola proses pencarian kerja dan lamaran.

### Data Lamaran

-   Nama perusahaan.
-   Posisi.
-   Sumber lowongan.
-   Tanggal melamar.
-   Status.
-   Link lowongan.
-   Catatan.

### Status

-   WISHLIST.
-   APPLIED.
-   SCREENING.
-   INTERVIEW.
-   TECHNICAL_TEST.
-   OFFERING.
-   ACCEPTED.
-   REJECTED.
-   WITHDRAWN.

### Fitur

-   Tambah lamaran.
-   Edit lamaran.
-   Hapus lamaran.
-   Timeline seleksi.
-   Buka link lowongan.
-   Hitungan proses aktif.
-   Filter status.
-   Riwayat proses lamaran.

------------------------------------------------------------------------

## 5.11 Investments

**Route konseptual:** Investments

Mengelola portofolio investasi saham.

### Data Holding

-   Ticker.
-   Nama perusahaan.
-   Lot awal.
-   Harga beli per lembar.
-   Tanggal beli.
-   Take Profit.
-   Cut Loss.
-   Catatan.

### Harga Saham

-   Mengambil harga saham melalui layanan data eksternal.
-   Mendukung ticker IDX dengan suffix .JK jika sumber mendukung.
-   Cache harga 60 detik.
-   Menampilkan fallback jika harga tidak tersedia.

### Transaksi

-   BUY.
-   SELL.
-   Tanggal.
-   Lot.
-   Harga per lembar.

### Perhitungan

-   1 lot = 100 lembar.
-   Average buy price.
-   Current lot.
-   Nilai portofolio.
-   Unrealized P/L.
-   Realized P/L.
-   Persentase untung/rugi.

### TP/CL

-   Target harga.
-   Jarak persentase terhadap harga terkini.
-   Badge mendekati TP atau CL.

### Dashboard

-   Total nilai investasi.
-   Total modal.
-   Total untung/rugi.
-   Top tiga holding.

### Catatan

Harga saham bersifat informatif dan tidak digunakan sebagai rekomendasi
investasi.

------------------------------------------------------------------------

## 5.12 Settings

**Route konseptual:** Settings

### Profil

-   Lihat profil.
-   Ubah nama pengguna.
-   Tampilkan email.
-   Avatar opsional.

### Preferensi

-   Light Mode.
-   Dark Mode.
-   System Theme.
-   Zona waktu Asia/Jakarta.

### Sistem

-   Status koneksi.
-   Status sinkronisasi.
-   Informasi versi aplikasi.
-   Informasi backend.
-   Pengaturan notifikasi.

### Data Management

-   Ekspor data.
-   Backup.
-   Restore.
-   Hapus data dengan konfirmasi.

------------------------------------------------------------------------

# 6. Cross-Application Features

## 6.1 Navigation

-   Bottom navigation.
-   Navigation drawer.
-   Navigasi modul.
-   Header dinamis.
-   Judul halaman sesuai modul.

## 6.2 Theme

-   Light mode.
-   Dark mode.
-   System default.
-   Persistensi preferensi menggunakan DataStore.
-   Transisi tema yang halus.

## 6.3 Notifications

Notifikasi mencakup: - Tugas mendekati deadline maksimal tiga hari. -
Agenda terdekat. - Ulang tahun maksimal tujuh hari. - Jadwal
interview. - Pengingat pribadi.

Fitur: - Notification center. - Tandai sudah dibaca. - Navigasi ke modul
terkait. - Pengaturan notifikasi.

Implementasi menggunakan Android Notification dan WorkManager. FCM dapat
digunakan untuk kebutuhan push notification dari server.

## 6.4 Search & Filter

Komponen pencarian dan filter reusable.

Diterapkan pada: - Tasks. - Notes. - Projects. - Finance. - Birthdays. -
Career. - Investments.

## 6.5 Animations

Animasi menggunakan Compose Animation.

-   Page transition.
-   Animated counter.
-   Card elevation.
-   Smooth modal transition.
-   Progress animation.
-   Dashboard entrance animation.
-   Loading animation.

Semua animasi harus mempertimbangkan performa perangkat dan preferensi
reduced motion.

## 6.6 UX

-   Empty state.
-   Loading state.
-   Error state.
-   Konfirmasi penghapusan.
-   Snackbar feedback.
-   Format tanggal Indonesia.
-   Format mata uang IDR.
-   Responsive layout untuk berbagai ukuran layar.
-   Aksesibilitas.
-   Validasi form.

------------------------------------------------------------------------

# 7. Database Design

Database cloud menggunakan PostgreSQL Supabase.

Semua tabel menggunakan UUID sebagai primary key.

Setiap tabel utama memiliki: - id. - created_at. - updated_at.

Untuk sinkronisasi offline: - sync_status. - deleted_at jika menggunakan
soft delete.

## 7.1 Daftar Tabel

### User

-   profiles

### Productivity

-   tasks

### Work

-   work_items
-   work_milestones

### Projects

-   projects

### Calendar

-   calendar_events
-   important_dates

### Notes

-   notes
-   note_categories (jika kategori dinormalisasi)

### Finance

-   transactions
-   budgets
-   savings_goals

### Learning

-   learning_tracks

### Career

-   job_applications

### Investments

-   stock_holdings
-   stock_transactions

## 7.2 Relasi

-   profiles memiliki banyak tasks.
-   profiles memiliki banyak notes.
-   profiles memiliki banyak work_items.
-   profiles memiliki banyak projects.
-   profiles memiliki banyak calendar_events.
-   profiles memiliki banyak important_dates.
-   profiles memiliki banyak transactions.
-   profiles memiliki banyak learning_tracks.
-   profiles memiliki banyak job_applications.
-   profiles memiliki banyak stock_holdings.
-   work_items memiliki banyak work_milestones.
-   tasks dapat terhubung ke work_items.
-   tasks dapat terhubung ke projects.
-   stock_holdings memiliki banyak stock_transactions.

## 7.3 Database Security

-   RLS wajib diterapkan pada seluruh tabel yang dapat diakses melalui
    API.
-   Pengguna hanya boleh mengakses data miliknya sendiri.
-   Jangan pernah memasukkan service_role key ke aplikasi Android.
-   Gunakan publishable/anon key dengan RLS yang benar.
-   Operasi sensitif harus divalidasi di backend.
-   Database password dan secret key disimpan dengan aman.

------------------------------------------------------------------------

# 8. Offline-First Requirements

Room menjadi sumber data lokal untuk pengalaman penggunaan sehari-hari.

Ketentuan:

1.  Pengguna dapat membuka catatan tanpa internet.
2.  Pengguna dapat membuat dan mengedit catatan secara offline.
3.  Pengguna dapat mengelola tugas secara offline.
4.  Perubahan disimpan terlebih dahulu ke Room.
5.  Sinkronisasi berjalan ketika internet tersedia.
6.  Data yang gagal disinkronkan tidak boleh hilang.
7.  Status sinkronisasi ditampilkan kepada pengguna.
8.  Data yang dihapus harus ikut dihapus di cloud setelah sinkronisasi.
9.  Konflik perubahan harus ditangani secara konsisten.

Untuk versi pertama, sinkronisasi dapat menggunakan pendekatan
last-write-wins berdasarkan updated_at dengan mekanisme pencatatan
konflik. Data lokal tidak boleh ditimpa secara diam-diam ketika konflik
belum terselesaikan.

------------------------------------------------------------------------

# 9. Non-Functional Requirements

## Performance

-   Navigasi antarhalaman harus responsif.
-   List menggunakan pagination jika diperlukan.
-   Hindari query database berulang yang tidak diperlukan.
-   Grafik tidak boleh membuat UI tersendat.

## Security

-   RLS pada seluruh tabel.
-   Validasi input.
-   Secure local storage untuk informasi sensitif.
-   Tidak menyimpan secret key backend di aplikasi.
-   Backup data secara berkala.

## Reliability

-   Penanganan kegagalan jaringan.
-   Retry sinkronisasi.
-   Data tidak hilang saat aplikasi ditutup.
-   Penanganan error yang jelas.

## Maintainability

-   Modular architecture.
-   Reusable components.
-   Repository pattern.
-   Pemisahan UI, business logic, dan data.
-   Konsistensi penamaan file dan package.

------------------------------------------------------------------------

# 10. Project Structure

Struktur awal yang direkomendasikan:

``` text
com.lifeos.app/
│
├── core/
│   ├── common/
│   ├── designsystem/
│   ├── navigation/
│   ├── database/
│   ├── network/
│   ├── sync/
│   ├── notification/
│   └── util/
│
├── data/
│   ├── local/
│   ├── remote/
│   ├── repository/
│   └── mapper/
│
├── domain/
│   ├── model/
│   ├── repository/
│   └── usecase/
│
├── feature/
│   ├── dashboard/
│   ├── tasks/
│   ├── work/
│   ├── projects/
│   ├── calendar/
│   ├── birthdays/
│   ├── notes/
│   ├── finance/
│   ├── learning/
│   ├── career/
│   ├── investments/
│   └── settings/
│
└── LifeOSApplication.kt
```

Setiap feature memiliki: - data (jika diperlukan). - domain. -
presentation. - components.

Struktur dapat dikembangkan menjadi multi-module Gradle ketika proyek
semakin besar.

------------------------------------------------------------------------

# 11. Development Roadmap

## Phase 1 --- Foundation

-   [ ] Setup Android Studio.
-   [ ] Setup Kotlin dan Jetpack Compose.
-   [ ] Setup MVVM.
-   [ ] Setup Room.
-   [ ] Setup Supabase.
-   [ ] Setup Navigation.
-   [ ] Setup Theme.
-   [ ] Setup dependency injection.

## Phase 2 --- Core Modules

-   [ ] Dashboard.
-   [ ] Notes.
-   [ ] Tasks.
-   [ ] Projects.
-   [ ] Work Management.

## Phase 3 --- Personal Management

-   [ ] Calendar.
-   [ ] Birthdays.
-   [ ] Personal Finance.

## Phase 4 --- Growth & Career

-   [ ] Learning Tracks.
-   [ ] Career Tracker.
-   [ ] Investments.

## Phase 5 --- Synchronization

-   [ ] Room synchronization.
-   [ ] Supabase integration.
-   [ ] Offline support.
-   [ ] Conflict handling.
-   [ ] Retry mechanism.

## Phase 6 --- Polish

-   [ ] Dashboard charts.
-   [ ] Notifications.
-   [ ] Animations.
-   [ ] Empty states.
-   [ ] Loading states.
-   [ ] Error handling.
-   [ ] UI consistency.

## Phase 7 --- Testing & Release

-   [ ] Unit testing.
-   [ ] Repository testing.
-   [ ] ViewModel testing.
-   [ ] Database testing.
-   [ ] Integration testing.
-   [ ] Manual testing.
-   [ ] APK release.

------------------------------------------------------------------------

# 12. Testing Requirements

## Functional Testing

-   Semua CRUD berjalan.
-   Pencarian menghasilkan data yang benar.
-   Filter berjalan.
-   Perhitungan keuangan benar.
-   Progress milestone benar.
-   Perhitungan investasi benar.
-   Kalender menampilkan tanggal yang tepat.

## Offline Testing

-   Buat data tanpa internet.
-   Edit data tanpa internet.
-   Hapus data tanpa internet.
-   Hubungkan kembali internet.
-   Pastikan sinkronisasi berhasil.

## Security Testing

-   Pengguna tidak dapat mengakses data milik akun lain.
-   RLS berjalan pada seluruh tabel.
-   Secret key tidak ditemukan di APK.
-   Operasi yang tidak diizinkan harus ditolak.

## UI Testing

-   Light mode.
-   Dark mode.
-   Berbagai ukuran layar.
-   Loading dan error.
-   Navigasi.
-   Form validation.

------------------------------------------------------------------------

# 13. MVP Scope

Prioritas versi pertama:

1.  Authentication.
2.  Dashboard.
3.  Notes.
4.  Tasks.
5.  Categories.
6.  Search.
7.  Room local database.
8.  Supabase cloud database.
9.  Basic synchronization.
10. Dark/Light mode.

Setelah MVP stabil, seluruh modul lainnya dikembangkan secara bertahap.

------------------------------------------------------------------------

# 14. Future Development

Fitur yang dapat ditambahkan di masa mendatang:

-   Rich text editor.
-   Global search.
-   Advanced calendar.
-   Recurring tasks.
-   Advanced budget management.
-   Savings goals.
-   Learning resources.
-   Project milestones.
-   Export PDF/CSV.
-   Backup and restore.
-   Widget Android.
-   Biometric lock.
-   AI personal assistant.
-   Voice notes.
-   Web dashboard.
-   Multi-device synchronization.

------------------------------------------------------------------------

# 15. Definition of Done

Sebuah fitur dianggap selesai apabila:

1.  UI sudah dibuat sesuai design system.
2.  CRUD berfungsi dengan benar.
3.  Data tersimpan di database lokal.
4.  Data dapat disinkronkan ke Supabase jika fitur sudah terintegrasi
    cloud.
5.  Validasi input berfungsi.
6.  Error handling tersedia.
7.  Loading dan empty state tersedia.
8.  Tidak ada data dummy pada fitur production.
9.  Tidak menyebabkan regresi pada modul lain.
10. Sudah diuji pada perangkat/emulator Android.

------------------------------------------------------------------------

# 16. Final Project Vision

LifeOS dikembangkan sebagai aplikasi Android native yang menjadi pusat
pengelolaan kehidupan pribadi.

Aplikasi harus memiliki: - Antarmuka modern dan premium. - Navigasi yang
mudah. - Database yang terstruktur. - Penggunaan offline. - Sinkronisasi
cloud. - Keamanan data pribadi. - Integrasi antarfitur. - Performa yang
baik. - Arsitektur yang mudah dikembangkan.

**Prinsip utama pengembangan:**

Build functional first, polish later.

Jangan hanya membuat tampilan. Setiap fitur harus memiliki alur kerja,
penyimpanan data, validasi, dan integrasi yang benar.

**Target akhir:** LifeOS menjadi satu aplikasi yang dapat digunakan
sehari-hari untuk mengelola pekerjaan, produktivitas, catatan, keuangan,
pembelajaran, karier, dan kehidupan pribadi secara terintegrasi.
