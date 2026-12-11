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

1. Jalankan MySQL di Laragon (port 3307).
2. Impor `backend/database/schema.sql`, lalu `backend/database/migrations/002_kolom_srs.sql`.
3. Salin `backend/.env.example` menjadi `backend/.env`, lalu isi kedua JWT secret.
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
| GET | /api/manhwa?search=&genreId= | Daftar, cari, dan filter manhwa |
| GET | /api/manhwa/:id | Detail manhwa |
| POST | /api/manhwa | Tambah manhwa (Admin) |
| PUT | /api/manhwa/:id | Ubah manhwa (Admin) |
| DELETE | /api/manhwa/:id | Hapus manhwa (Admin) |
| GET | /api/genres?search= | Daftar dan cari genre |
| POST | /api/genres | Tambah genre (Admin) |
| PUT | /api/genres/:id | Ubah genre (Admin) |
| DELETE | /api/genres/:id | Hapus genre (Admin), ditolak jika masih dipakai manhwa |

## Status Fitur

| Fitur | Status | Minggu |
|---|---|---|
| Setup repo dan project Android | Selesai | 1 |
| README awal | Selesai | 1 |
| [ERD 6 entitas](docs/ERD.md) | Selesai | 1 |
| Skema database MySQL | Selesai | 1 |
| Backend dan koneksi database | Selesai | 1 |
| Register (API) | Selesai | 1 |
| Login dengan JWT (API) | Selesai | 1 |
| Kerangka MVVM dan Navigation Compose | Selesai | 1 |
| UI login/register dengan validasi | Selesai | 2 |
| Refresh token otomatis | Selesai | 2 |
| Cek sesi dan logout | Selesai | 2 |
| UI berbeda untuk Admin dan User | Selesai (menu awal) | 2 |
| CRUDS Manhwa dan Genre (Admin) | Selesai | 3 |
| Upload dan tampil cover | Selesai | 3 |
| CRUDS Progres Baca | Belum | 4 |
| CRUDS Catatan | Belum | 5 |
| CRUDS Koleksi | Belum | 5 |
| Pengaturan akun | Belum | 5 |
| Finalisasi, validasi, dan error handling | Belum | 6 |

## Log Mingguan

| Minggu | Pekerjaan | Status |
|---|---|---|
| 1 | ERD, skema database, backend, register, login, kerangka MVVM dan navigasi. | Selesai |
| 2 | Refresh token otomatis, cek sesi, logout, tampilan per role, validasi dan desain login/register. | Selesai |
| 3 | CRUDS Manhwa dan Genre oleh Admin, filter genre dan pencarian judul, chapter terbaru dan status terbit, memilih cover dari perangkat, menyimpan salinan cover di storage lokal, dan menampilkan cover pada kartu dan halaman detail manhwa. | Selesai |
| 4 | Progres Baca | Belum |
| 5 | Catatan, Koleksi, dan Pengaturan akun | Belum |
| 6 | Finalisasi | Belum |