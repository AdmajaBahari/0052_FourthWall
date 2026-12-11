# FourthWall

Aplikasi mobile untuk mencatat progres baca dan catatan pribadi manhwa.

Project Akhir mata kuliah Pengembangan Aplikasi Mobile (PAM) 2026  
Program Studi Teknologi Informasi, Universitas Muhammadiyah Yogyakarta (UMY)

**Nama:** Admaja Bahari  
**Tema:** Hiburan

## Deskripsi

FourthWall membantu pembaca manhwa mencatat sampai chapter berapa mereka membaca, menyimpan catatan pribadi, dan mengelompokkan manhwa ke dalam koleksi. Katalog manhwa dan genre dikelola oleh Admin, sedangkan progres, catatan, dan koleksi dikelola oleh masing-masing User.

## Role

| Role | Hak akses |
|---|---|
| Admin | Mengelola katalog Manhwa dan Genre |
| User | Mengelola Progres Baca, Catatan, dan Koleksi miliknya sendiri |

## Entitas Data

1. User
2. Manhwa
3. Genre
4. Progres Baca (status: Reading, Completed, On Hold, Dropped)
5. Catatan
6. Koleksi (relasi many-to-many dengan Manhwa)

## Tech Stack

- Android: Kotlin, Jetpack Compose, Navigation Compose, arsitektur MVVM
- Backend: Node.js, Express, Sequelize (REST API, JSON)
- Database: MySQL (Laragon)
- Autentikasi: JWT (access token dan refresh token)
- Penyimpanan lokal: DataStore (token), cover manhwa di storage lokal

## Struktur Repo

    FourthWall-App/
    |-- app/       -> aplikasi Android (Jetpack Compose)
    |-- backend/   -> REST API dan database
    |-- docs/      -> ERD dan dokumen pendukung
    |-- README.md

## Cara Menjalankan

1. Buka Laragon, klik **Start All** dan pastikan MySQL berjalan (default port `3307`, atau sesuaikan `DB_PORT` di `backend/.env` jika Laragon memakai port `3306`).
2. Buat database `fourthwall` di MySQL (via phpMyAdmin / HeidiSQL di Laragon), lalu impor `backend/database/schema.sql` dan `backend/database/migrations/002_kolom_srs.sql`.
3. Salin `backend/.env.example` menjadi `backend/.env`, pastikan konfigurasi MySQL Laragon sesuai (`DB_HOST=127.0.0.1`, `DB_PORT=3307`, `DB_NAME=fourthwall`, `DB_USER=root`, `DB_PASS=` kosong), lalu isi `JWT_ACCESS_SECRET` dan `JWT_REFRESH_SECRET`.
4. Di folder `backend`:

        npm install
        node src/seed.js
        npm run dev

5. Buka project di Android Studio, lalu jalankan di emulator.

Akun admin dibuat oleh `backend/src/seed.js`.

## Endpoint API

| Method | Endpoint | Keterangan |
|---|---|---|
| POST | /api/auth/register | Daftar akun |
| POST | /api/auth/login | Login, mengembalikan access dan refresh token |
| POST | /api/auth/refresh | Meminta access token baru |
| GET | /api/auth/profile | Data pengguna yang sedang login |
| PUT | /api/auth/profile | Ubah nama pengguna akun yang sedang login (Admin/User) |
| PUT | /api/auth/password | Ubah password akun yang sedang login (Admin/User) |
| GET | /api/manhwa?search=&genreId= | Daftar, cari, dan filter manhwa |
| GET | /api/manhwa/:id | Detail manhwa |
| POST | /api/manhwa | Tambah manhwa (Admin) |
| PUT | /api/manhwa/:id | Ubah manhwa (Admin) |
| DELETE | /api/manhwa/:id | Hapus manhwa (Admin) |
| GET | /api/genres?search= | Daftar dan cari genre |
| POST | /api/genres | Tambah genre (Admin) |
| PUT | /api/genres/:id | Ubah genre (Admin) |
| DELETE | /api/genres/:id | Hapus genre (Admin), ditolak jika masih dipakai manhwa |
| GET | /api/progres?search=&status= | Daftar, cari, dan filter progres baca milik User |
| GET | /api/progres/ringkasan | Ringkasan Home: jumlah Reading, Completed, Catatan, dan streak |
| GET | /api/progres/:id | Detail progres (User) |
| POST | /api/progres | Tambah progres, satu per manhwa (User) |
| PUT | /api/progres/:id | Ubah chapter terakhir dan status (User) |
| DELETE | /api/progres/:id | Hapus progres (User) |
| GET | /api/catatan?search=&manhwaId= | Daftar dan cari catatan milik User (judul/isi) |
| GET | /api/catatan/:id | Detail catatan milik User |
| POST | /api/catatan | Tambah catatan pada manhwa (User) |
| PUT | /api/catatan/:id | Ubah judul dan isi catatan (User) |
| DELETE | /api/catatan/:id | Hapus catatan milik User |
| GET | /api/koleksi?search= | Daftar dan cari koleksi milik User |
| GET | /api/koleksi/:id | Detail koleksi beserta daftar manhwa (User) |
| POST | /api/koleksi | Buat koleksi baru (User) |
| PUT | /api/koleksi/:id | Ubah nama dan deskripsi koleksi (User) |
| DELETE | /api/koleksi/:id | Hapus koleksi milik User |
| POST | /api/koleksi/:id/manhwa | Tambah manhwa ke dalam koleksi (User) |
| DELETE | /api/koleksi/:id/manhwa/:manhwaId | Keluarkan manhwa dari koleksi (User) |

## Status Fitur

| Fitur | Status |
|---|---|
| Autentikasi (Register, Login, Refresh Token, Logout) | Selesai (Backend & Android) |
| Genre (CRUDS) | Selesai (Backend & Android) |
| Manhwa (CRUDS, Cover Lokal, Filter Genre) | Selesai (Backend & Android) |
| Progres Baca, Ringkasan Home & Streak | Selesai (Backend & Android) |
| Catatan (CRUDS, Pencarian, Detail dari Home & Detail Manhwa) | Selesai (Backend & Android) |
| Koleksi (Many-to-Many Manhwa, Detail & Kelola Isi Koleksi) | Selesai (Backend & Android) |
| Pengaturan Akun (Ubah Nama & Password) | Selesai (Backend & Android) |
| Navigasi Utama (Floating Pill Navbar, Menu Avatar & Glass Bottom Bar) | Selesai (Android - sesuai Figma) |

## Log Mingguan

| Tanggal (`git log`) | Capaian Utama |
|---|---|
| 2026-11-12 | Inisialisasi project Android Jetpack Compose, README awal, serta struktur folder `backend/` dan `docs/` |
| 2026-11-19 | Penambahan dependensi Navigation Compose & ViewModel, struktur paket MVVM, dan kerangka layar login/register/home |
| 2026-11-27 s.d. 2026-11-28 | Backend autentikasi JWT (register, login, refresh, profile, seed admin), DataStore token, `LoginScreen`/`RegisterScreen`, dan ERD 6 entitas |
| 2026-12-11 | Sesi login/splash/logout per role, migrasi kolom SRS, fitur Genre, Manhwa + cover lokal, Progres Baca & streak, Catatan, Koleksi (many-to-many), Pengaturan Akun, penyesuaian UI Figma, avatar Admin, serta notifikasi popup |
