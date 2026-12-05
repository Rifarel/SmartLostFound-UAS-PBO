# Smart Lost and Found Management System
Aplikasi desktop Java Swing + MySQL untuk project UAS PBO tema D08 (Smart Lost and Found Management System).

## Stack
- Java 17+
- Apache NetBeans IDE 31 (Maven project)
- XAMPP MySQL / MariaDB
- JDBC MySQL Connector/J 9.1.0 (diunduh otomatis oleh Maven saat project dibuka/build)

## Fitur implementasi
- Registrasi dan login dengan role PENGGUNA / ADMIN.
- Pelaporan barang hilang dan ditemukan.
- Daftar, pencarian, filter, dan riwayat laporan.
- Pencocokan otomatis berbasis nama, kategori, ciri-ciri/deskripsi, lokasi, dan kedekatan waktu.
- Notifikasi kemungkinan kecocokan.
- Pengajuan klaim dan verifikasi oleh admin (setujui, tolak, atau minta bukti tambahan).
- Admin dapat mengelola status laporan.
- Penyimpanan MySQL menggunakan JDBC dan prepared statement.
- Password disimpan sebagai PBKDF2 hash, bukan plaintext.

Dokumentasi lengkap: `PANDUAN_SETUP.md`, `DESAIN_IMPLEMENTASI.md`, dan `docs/SCENARIO_PENGUJIAN.md`.

## Menjalankan
1. Jalankan Apache dan MySQL dari XAMPP.
2. Jalankan SQL pada `database/schema.sql` melalui XAMPP Shell / MySQL command line.
3. Pastikan konfigurasi di `config/DatabaseConnection.java` cocok dengan MySQL lokal Anda.
4. Buka folder project ini dari NetBeans sebagai Maven Project (Open Project, pilih folder yang berisi `pom.xml`).
5. Tunggu Maven mengunduh dependency, lalu Run Project.
6. Daftar akun pertama melalui halaman Registrasi. Untuk menjadikannya admin, jalankan SQL:
   `UPDATE pengguna SET role='ADMIN' WHERE email='email-yang-didaftarkan';`
   Logout lalu login kembali.

Default koneksi XAMPP yang umum dipakai pada instalasi lokal:
- Host: localhost
- Port: 3306
- Database: smart_lost_found
- Username: root
- Password: (kosong)

Ubah konstanta DB_URL, DB_USER, dan DB_PASSWORD jika konfigurasi MySQL Anda berbeda.
