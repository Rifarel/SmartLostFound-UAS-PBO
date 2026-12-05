# PANDUAN SETUP DAN MENJALANKAN PROJECT
## Smart Lost & Found Management System — UAS PBO D008

Panduan ini disesuaikan dengan project Java Swing hasil penerapan desain Google Stitch. Project menggunakan Apache NetBeans IDE 31, Java 17 atau lebih baru, Maven, dan MySQL melalui XAMPP.

## 1. Persiapan

Pastikan tersedia:
1. Apache NetBeans IDE 31.
2. JDK 17 atau JDK 21.
3. XAMPP dengan MySQL/MariaDB.
4. Koneksi internet pada saat pertama kali Maven mengunduh `mysql-connector-j`.

## 2. Membuka project di NetBeans

1. Ekstrak folder `SmartLostFound` dari ZIP project.
2. Buka Apache NetBeans IDE 31.
3. Pilih **File → Open Project**.
4. Pilih folder `SmartLostFound` yang memiliki file `pom.xml`.
5. Klik **Open Project** dan tunggu proses Maven selesai.
6. Jika NetBeans meminta reload atau mengunduh dependency, pilih **Reload/Download**.

Project ini merupakan Maven Project. Tidak perlu membuat Java Application baru atau membuat package secara manual.

## 3. Membuat database MySQL

1. Buka XAMPP Control Panel.
2. Klik **Start** pada layanan **MySQL**.
3. Klik **Shell**, kemudian jalankan:

```bash
mysql -u root -p
```

Jika root tidak menggunakan password, tekan Enter ketika diminta password. Jalankan file schema dengan path sesuai lokasi project:

```sql
SOURCE C:/lokasi/project/SmartLostFound/database/schema.sql;
```

File `database/schema.sql` membuat database `smart_lost_found`, seluruh tabel, relasi foreign key, index, dan kategori awal.

Verifikasi:

```sql
USE smart_lost_found;
SHOW TABLES;
```

Tabel yang dibuat adalah `pengguna`, `kategori`, `lokasi`, `barang`, `laporan`, `pencocokan`, `notifikasi`, `pengajuan_klaim`, dan `verifikasi`.

## 4. Mengatur koneksi database

Buka file:

```text
src/main/java/id/unsil/lostfound/config/DatabaseConnection.java
```

Konfigurasi default untuk XAMPP lokal:

```java
private static final String DEFAULT_URL =
    "jdbc:mysql://localhost:3306/smart_lost_found"
    + "?useSSL=false&serverTimezone=Asia/Jakarta&allowPublicKeyRetrieval=true&characterEncoding=utf8";
private static final String DEFAULT_USER = "root";
private static final String DEFAULT_PASSWORD = "";
```

Sesuaikan `DEFAULT_URL`, `DEFAULT_USER`, dan `DEFAULT_PASSWORD` dengan konfigurasi MySQL komputer Anda. Jika port MySQL bukan `3306`, ubah angka port pada URL.

Sebagai alternatif, konfigurasi dapat diberikan melalui JVM properties atau environment variables:

| Pengaturan | JVM property | Environment variable |
|---|---|---|
| URL | `lostfound.db.url` | `LOSTFOUND_DB_URL` |
| Username | `lostfound.db.user` | `LOSTFOUND_DB_USER` |
| Password | `lostfound.db.password` | `LOSTFOUND_DB_PASSWORD` |

Jangan mengunggah password database ke repository publik.

## 5. Menjalankan aplikasi

1. Pastikan database sudah dibuat dan layanan MySQL XAMPP berjalan.
2. Klik kanan project di NetBeans.
3. Pilih **Clean and Build** dan pastikan hasilnya `BUILD SUCCESS`.
4. Klik kanan project → **Run**, atau tekan **F6**.
5. Aplikasi akan membuka halaman beranda publik. Tombol **Masuk** dan **Daftar** membuka popup autentikasi.

Main class project:

```text
id.unsil.lostfound.App
```

Halaman beranda publik dapat dibuka meskipun database belum aktif. Koneksi database baru diperlukan saat pengguna melakukan login atau registrasi.

## 6. Membuat akun ADMIN

Registrasi publik selalu membuat role `PENGGUNA`. Role administrator harus diberikan secara manual melalui database.

1. Daftarkan akun melalui tombol **Daftar**.
2. Buka XAMPP Shell dan masuk ke MySQL.
3. Jalankan SQL berikut dengan email yang benar:

```sql
USE smart_lost_found;
UPDATE pengguna
SET role = 'ADMIN'
WHERE email = 'email-admin@example.com';
```

4. Verifikasi:

```sql
SELECT id_pengguna, nama, email, role
FROM pengguna
WHERE email = 'email-admin@example.com';
```

5. Login kembali. Menu administrator akan muncul sesuai role akun.

Jangan memberikan akses akun admin kepada pengguna biasa.

## 7. Struktur project

```text
SmartLostFound/
├── pom.xml
├── database/
│   └── schema.sql
├── docs/
│   ├── SCENARIO_PENGUJIAN.md
│   └── PANDUAN_REVISI_UI.md
├── src/main/java/id/unsil/lostfound/
│   ├── App.java
│   ├── config/DatabaseConnection.java
│   ├── controller/
│   ├── dao/
│   ├── model/
│   ├── ui/
│   │   ├── LandingFrame.java
│   │   ├── AuthDialog.java
│   │   ├── LoginFrame.java
│   │   ├── DashboardFrame.java
│   │   └── UiStyle.java
│   └── util/PasswordUtil.java
└── src/main/resources/assets/
    ├── logo-smart-lost-found.png
    └── hero-lost-found.png
```

## 8. Fitur yang dipertahankan

- Registrasi dan login dengan role `PENGGUNA` / `ADMIN`.
- Pelaporan barang hilang dan ditemukan.
- Pencarian laporan berdasarkan nama, kategori, ciri-ciri, lokasi, dan jenis laporan.
- Riwayat laporan milik pengguna.
- Pencocokan otomatis antara laporan kehilangan dan penemuan.
- Notifikasi kemungkinan kecocokan serta perubahan status klaim.
- Pengajuan klaim kepemilikan dan pelengkapan bukti.
- Verifikasi admin: setujui, tolak, atau minta bukti tambahan.
- Pengubahan status laporan oleh admin.
- Daftar pengguna khusus admin dalam mode baca-saja.

## 9. Alur uji fungsi utama

1. **Registrasi dan login:** buat akun pengguna, kemudian login melalui popup.
2. **Laporan kehilangan:** pengguna membuat laporan `KEHILANGAN`, lalu memeriksa halaman Riwayat Saya.
3. **Pencocokan:** akun pengguna lain membuat laporan `PENEMUAN` dengan informasi yang relevan. Sistem menghitung skor kecocokan dan membuat notifikasi apabila skor memenuhi ambang pada controller.
4. **Klaim:** pengguna membuka Cari Barang dan mengajukan bukti kepemilikan atas laporan penemuan milik pengguna lain.
5. **Verifikasi:** admin membuka Verifikasi Klaim dan memilih `DISETUJUI`, `DITOLAK`, atau `BUTUH_BUKTI`.
6. **Pelengkapan bukti:** pengguna melengkapi bukti untuk klaim yang berstatus `BUTUH_BUKTI`.
7. **Pengelolaan status:** admin mengubah status laporan melalui halaman Kelola Laporan.

## 10. Catatan implementasi antarmuka

- Desain HTML Stitch diterjemahkan ke Java Swing; file HTML tidak dijalankan langsung oleh NetBeans.
- Aset logo dan ilustrasi yang digunakan diekstrak dari ZIP Stitch dan disimpan di `src/main/resources/assets/`.
- Formulir dan tabel tidak berisi data contoh. Data akan muncul setelah terhubung ke database dan transaksi dibuat.
- Sidebar permanen diganti dengan navbar horizontal di bagian atas.
- Login dan registrasi ditampilkan sebagai popup modal.
- Perubahan utama berada pada package `ui`. Controller, DAO, model, dan struktur database tetap dipakai.


## Catatan tampilan terbaru

Versi ini menggunakan latar mint terang. Navbar Beranda/Cara Kerja memiliki indikator aktif dinamis, judul halaman workspace dipusatkan, dan popup login/registrasi menampilkan efek blur pada jendela di belakangnya. Kartu langkah pada bagian Cara Kerja juga menggunakan perataan tengah yang konsisten.
