# PANDUAN SETUP DAN MENJALANKAN PROJECT
## Smart Lost and Found Management System — D08 UAS PBO

Panduan ini ditujukan untuk Apache NetBeans IDE 31, JDK 17 atau lebih baru, dan XAMPP.

---

## A. Persiapan perangkat lunak

Pastikan sudah tersedia:
1. Apache NetBeans IDE 31.
2. JDK 17 atau JDK 21 (NetBeans harus menggunakan JDK tersebut).
3. XAMPP dengan layanan MySQL/MariaDB.
4. Koneksi internet saat pertama kali membuka project Maven agar dependency JDBC dapat diunduh.

Project menggunakan Java Swing untuk antarmuka desktop, MySQL untuk penyimpanan, dan JDBC untuk koneksi.

## B. Menyalakan database melalui XAMPP

1. Buka **XAMPP Control Panel**.
2. Klik **Start** pada baris **MySQL**. Apache tidak wajib dinyalakan untuk aplikasi desktop ini.
3. Pastikan status MySQL berubah menjadi Running.
4. Port default yang dipakai project adalah `3306`. Bila XAMPP Anda memakai port lain, catat port tersebut.

## C. Membuat database dari XAMPP Shell / terminal

### Cara 1 — menjalankan file SQL (disarankan)

1. Ekstrak folder project `SmartLostFound`.
2. Di XAMPP Control Panel, klik tombol **Shell**.
3. Masuk ke MySQL client:

```bash
mysql -u root -p
```

Jika akun root tidak memiliki password, ketika muncul prompt password cukup tekan Enter. Jika MySQL Anda memang tanpa password dan perintah `-p` memunculkan masalah, gunakan:

```bash
mysql -u root
```

4. Jalankan file database. Ganti path berikut sesuai lokasi folder project Anda. Gunakan garis miring `/` pada path:

```sql
SOURCE C:/Users/NAMA-ANDA/Downloads/SmartLostFound/database/schema.sql;
```

File `schema.sql` otomatis membuat database `smart_lost_found`, seluruh tabel, relasi foreign key, index, dan kategori awal.

5. Verifikasi hasilnya:

```sql
SHOW DATABASES;
USE smart_lost_found;
SHOW TABLES;
```

Tabel yang seharusnya muncul:
- `pengguna`
- `kategori`
- `lokasi`
- `barang`
- `laporan`
- `pencocokan`
- `notifikasi`
- `pengajuan_klaim`
- `verifikasi`

6. Keluar dari MySQL:

```sql
EXIT;
```

### Cara 2 — membuat database dan tabel dengan mengetik SQL

File `database/schema.sql` sudah berisi seluruh perintah. Jika ingin membuat database secara manual, buka MySQL client lalu jalankan file tersebut dengan perintah `SOURCE` di atas. Tidak perlu membuat tabel satu per satu secara terpisah.

## D. Mengatur koneksi Java ke XAMPP

Buka file:

```text
src/main/java/id/unsil/lostfound/config/DatabaseConnection.java
```

Konfigurasi default:

```java
private static final String DB_URL = "jdbc:mysql://localhost:3306/smart_lost_found"
        + "?useSSL=false&serverTimezone=Asia/Jakarta&allowPublicKeyRetrieval=true&characterEncoding=utf8";
private static final String DB_USER = "root";
private static final String DB_PASSWORD = "";
```

Sesuaikan dengan XAMPP Anda:
- Jika port MySQL tetap 3306, biarkan URL seperti di atas.
- Jika port MySQL 3307, ubah `3306` menjadi `3307`.
- Jika root memiliki password, isi `DB_PASSWORD` dengan password tersebut.
- Username default XAMPP umumnya `root`, tetapi ikuti konfigurasi lokal Anda.

Jangan menambahkan tanda kutip tambahan di dalam nilai password. Untuk project kampus yang dipakai di komputer sendiri, konfigurasi ini cukup. Untuk aplikasi produksi, kredensial sebaiknya disimpan di environment variable, bukan source code.

## E. Membuka project di Apache NetBeans IDE 31

Project ini sudah disusun sebagai **Maven Project**. Anda tidak perlu membuat Java Application kosong dan menyalin semua class secara manual.

1. Ekstrak `SmartLostFound_Source.zip` ke folder kerja, misalnya `D:/Project/SmartLostFound`.
2. Buka Apache NetBeans IDE 31.
3. Pilih **File → Open Project**.
4. Pilih folder `SmartLostFound` yang di dalamnya terdapat file `pom.xml`.
5. Klik **Open Project**.
6. Tunggu NetBeans memuat project dan Maven mengunduh dependency `mysql-connector-j`.
7. Jika muncul pertanyaan untuk mengunduh dependency atau melakukan project reload, pilih Yes/Reload.
8. Pastikan project terbuka tanpa ikon error merah.

## F. Struktur folder dan lokasi setiap kode

Semua file Java sudah tersedia di folder berikut. Package Java harus dipertahankan sesuai struktur foldernya.

```text
SmartLostFound/
├── pom.xml
├── database/
│   └── schema.sql
├── src/main/java/id/unsil/lostfound/
│   ├── App.java
│   ├── config/
│   │   └── DatabaseConnection.java
│   ├── controller/
│   │   ├── AuthController.java
│   │   ├── ReportController.java
│   │   └── ClaimController.java
│   ├── dao/
│   │   ├── UserDAO.java
│   │   ├── ReportDAO.java
│   │   ├── MatchDAO.java
│   │   ├── NotificationDAO.java
│   │   └── ClaimDAO.java
│   ├── model/
│   │   ├── Pengguna.java
│   │   ├── Admin.java
│   │   ├── Barang.java
│   │   ├── Kategori.java
│   │   ├── Lokasi.java
│   │   ├── LaporanBarang.java
│   │   ├── LaporanKehilangan.java
│   │   ├── LaporanPenemuan.java
│   │   ├── HasilPencocokan.java
│   │   ├── Notifikasi.java
│   │   ├── PengajuanKlaim.java
│   │   └── Verifikasi.java
│   ├── ui/
│   │   ├── LoginFrame.java
│   │   ├── DashboardFrame.java
│   │   └── UiStyle.java
│   └── util/
│       └── PasswordUtil.java
└── README.md
```

Fungsi folder:
- `model`: representasi objek/entitas domain.
- `view/ui`: seluruh tampilan Java Swing.
- `controller`: mengatur alur proses antara antarmuka, model, dan DAO.
- `dao`: query database melalui JDBC (`PreparedStatement`).
- `config`: konfigurasi koneksi database.
- `util`: fungsi pendukung, termasuk hashing password.

Jika Anda membuat file Java secara manual, klik kanan package tujuan → **New → Java Class**, lalu samakan nama class dan package dengan struktur di atas. Namun, cara paling aman adalah membuka project yang sudah disediakan tanpa membuat ulang file.

## G. Menjalankan aplikasi

1. Pastikan MySQL di XAMPP masih Running.
2. Pastikan database `smart_lost_found` dan sembilan tabelnya sudah ada.
3. Di NetBeans, klik kanan project **Smart Lost and Found Management System**.
4. Pilih **Clean and Build**. Tunggu sampai hasilnya `BUILD SUCCESS`.
5. Klik kanan project → **Run** (atau tekan F6).
6. Halaman login akan muncul.

Jika NetBeans menanyakan Main Class, isi:

```text
id.unsil.lostfound.App
```

## H. Membuat akun ADMIN

Registrasi melalui aplikasi akan membuat akun dengan role `PENGGUNA`. Ini disengaja agar siapa pun tidak dapat mendaftarkan dirinya sebagai admin melalui form publik.

1. Jalankan aplikasi.
2. Klik **Daftar sekarang** dan buat akun yang akan dijadikan admin.
3. Kembali ke XAMPP Shell, masuk ke MySQL:

```bash
mysql -u root -p
```

4. Jalankan:

```sql
USE smart_lost_found;
UPDATE pengguna
SET role = 'ADMIN'
WHERE email = 'email-admin-yang-didaftarkan@example.com';
```

5. Pastikan perubahan:

```sql
SELECT id_pengguna, nama, email, role
FROM pengguna
WHERE email = 'email-admin-yang-didaftarkan@example.com';
```

6. Logout dari aplikasi, lalu login kembali menggunakan akun tersebut. Sidebar admin akan menampilkan menu **Kelola Laporan**, **Kelola Pengguna**, dan **Verifikasi Klaim**.

Jangan membagikan akun admin ke pengguna biasa.

## I. Alur uji coba fitur

### Skenario 1 — registrasi dan login
1. Daftarkan akun pengguna pertama.
2. Login menggunakan email dan password tersebut.
3. Pastikan dashboard terbuka.

### Skenario 2 — laporan kehilangan
1. Login sebagai pengguna A.
2. Buka **Buat Laporan**.
3. Pilih `KEHILANGAN`.
4. Isi nama barang, kategori, ciri-ciri, lokasi, waktu kejadian, dan deskripsi.
5. Simpan, lalu periksa halaman **Riwayat Saya**.

### Skenario 3 — laporan penemuan dan pencocokan otomatis
1. Daftarkan/login sebagai pengguna B (akun berbeda dari pengguna A).
2. Buat laporan `PENEMUAN` dengan kategori, nama, ciri-ciri, lokasi, dan waktu yang serupa dengan laporan kehilangan pengguna A.
3. Sistem menghitung skor kecocokan. Jika skornya minimal 48%, sistem menyimpan pasangan pada tabel `pencocokan` dan membuat notifikasi bagi pemilik laporan terkait.
4. Buka menu **Notifikasi**.

### Skenario 4 — pengajuan klaim
1. Pengguna yang merasa memiliki barang membuka **Cari Barang**.
2. Pilih laporan `PENEMUAN` milik pengguna lain.
3. Klik **Ajukan klaim**, lalu tulis bukti kepemilikan secara jelas.
4. Periksa menu **Klaim Saya**.

### Skenario 5 — verifikasi admin
1. Login menggunakan akun ADMIN.
2. Buka **Verifikasi Klaim**.
3. Pilih pengajuan, baca bukti, lalu pilih **Setujui**, **Tolak**, atau **Minta bukti tambahan**.
4. Hasil verifikasi tersimpan pada tabel `verifikasi`, status klaim diperbarui, dan pengguna menerima notifikasi.
5. Jika klaim disetujui, status laporan berubah menjadi `SELESAI`.

### Skenario 6 — pengelolaan laporan oleh admin
1. Login sebagai admin.
2. Buka **Kelola Laporan**.
3. Cari laporan dan pilih salah satu.
4. Klik **Ubah status** untuk mengubahnya menjadi `AKTIF`, `DALAM_PROSES`, `SELESAI`, atau `DIBATALKAN`.

## J. Status dan arti status

- `AKTIF`: laporan masih tersedia untuk ditangani/dicocokkan.
- `DALAM_PROSES`: laporan sedang ditangani.
- `SELESAI`: laporan selesai ditangani; dalam alur klaim, status ini diberikan ketika admin menyetujui klaim.
- `DIBATALKAN`: laporan dibatalkan.
- Status klaim: `MENUNGGU`, `BUTUH_BUKTI`, `DISETUJUI`, `DITOLAK`.

## K. Cara kerja pencocokan

Pencocokan yang diimplementasikan merupakan **heuristic scoring**, bukan machine learning. Bobotnya:
- Kategori sama: 25 poin.
- Kemiripan token nama barang: maksimal 25 poin.
- Kemiripan token ciri-ciri dan deskripsi: maksimal 25 poin.
- Kemiripan lokasi: maksimal 15 poin.
- Kedekatan waktu kejadian: maksimal 10 poin.

Total maksimal 100. Pasangan dengan skor minimal 48 disimpan sebagai kemungkinan kecocokan. Skor ini hanya membantu pencarian dan tidak menggantikan verifikasi manusia.

## L. Troubleshooting

### 1. `Communications link failure` / tidak bisa konek
- Pastikan MySQL XAMPP Running.
- Periksa port di XAMPP dan samakan dengan `DB_URL`.
- Pastikan username/password di `DatabaseConnection.java` benar.

### 2. `Unknown database 'smart_lost_found'`
- Jalankan kembali `SOURCE .../database/schema.sql` di MySQL client.
- Jalankan `SHOW DATABASES;` untuk memastikan database ada.

### 3. `Table doesn't exist`
- Pastikan menjalankan seluruh file `schema.sql`, bukan hanya perintah CREATE DATABASE.
- Jalankan `USE smart_lost_found; SHOW TABLES;`.

### 4. `No suitable driver` atau driver MySQL tidak ditemukan
- Pastikan project dibuka sebagai Maven Project melalui `pom.xml`.
- Pastikan dependency `mysql-connector-j` berhasil diunduh.
- Klik kanan project → Reload Project, lalu Clean and Build.

### 5. Port MySQL bukan 3306
- Ubah angka port pada `DB_URL` di `DatabaseConnection.java`.
- Contoh port 3307: `jdbc:mysql://localhost:3307/smart_lost_found?...`

### 6. Login admin masih dianggap pengguna biasa
- Pastikan query `UPDATE pengguna SET role='ADMIN' ...` berhasil.
- Logout dan login kembali agar role dibaca ulang dari database.

---

## Catatan implementasi

- Foto pada versi ini disimpan sebagai **path file lokal** pada kolom `foto`; file gambarnya tidak diunggah ke server atau disalin ke database. Saat demo, gunakan path yang tetap tersedia pada komputer tersebut.
- Matching merupakan rule-based heuristic dan perlu dijelaskan sebagai mekanisme pendukung, bukan penentu kepemilikan.
- Pengujian koneksi dan alur database akhir tetap perlu dilakukan pada komputer Anda karena kredensial, port, dan instalasi XAMPP bersifat lokal.
