# Smart Lost & Found Management System

Aplikasi desktop Java Swing + MySQL untuk UAS PBO tema D008. Tampilan diperbarui berdasarkan desain Google Stitch dengan navbar horizontal, beranda publik, serta popup login dan registrasi.

## Teknologi

- Java 17+
- Apache NetBeans IDE 31
- Maven
- Java Swing
- XAMPP MySQL/MariaDB + JDBC

## Fitur

- Registrasi dan login dengan role `PENGGUNA` / `ADMIN`.
- Pelaporan barang hilang dan ditemukan.
- Pencarian/filter dan riwayat laporan.
- Pencocokan otomatis laporan kehilangan dan penemuan.
- Notifikasi hasil kecocokan dan pembaruan klaim.
- Pengajuan klaim, pelengkapan bukti, dan verifikasi admin.
- Pengelolaan status laporan.
- Daftar pengguna khusus admin (baca-saja).

## Tampilan

- Beranda publik dengan aset logo dan ilustrasi dari ZIP Stitch.
- Navbar horizontal tanpa sidebar permanen.
- Popup modal login dan registrasi dengan efek blur pada latar.
- Background mint terang, indikator navbar Beranda/Cara Kerja yang dinamis, serta judul halaman workspace terpusat.
- Kartu statistik, tabel, badge status, empty state, dan formulir yang konsisten.
- Tidak ada data contoh yang dimasukkan ke tabel atau form.

## Menjalankan di NetBeans

1. Pastikan JDK 17+ dan XAMPP tersedia.
2. Start MySQL di XAMPP.
3. Jalankan `database/schema.sql` melalui MySQL client.
4. Sesuaikan `src/main/java/id/unsil/lostfound/config/DatabaseConnection.java` dengan konfigurasi MySQL lokal.
5. Buka folder yang berisi `pom.xml` melalui **File → Open Project** di NetBeans.
6. Tunggu dependency Maven selesai diunduh.
7. Pilih **Clean and Build**, lalu **Run**.

Aplikasi dibuka dari `id.unsil.lostfound.App`. Beranda publik dapat tampil sebelum koneksi database dibuat; koneksi diperlukan saat login/registrasi.

Panduan lengkap: `PANDUAN_SETUP.md`. Detail pemetaan UI Stitch: `docs/PANDUAN_REVISI_UI.md`.

## Akun Admin

Registrasi membuat role `PENGGUNA`. Untuk menetapkan akun admin setelah registrasi, jalankan SQL berikut dengan email akun yang sesuai:

```sql
USE smart_lost_found;
UPDATE pengguna SET role='ADMIN' WHERE email='email-admin@example.com';
```

## Keamanan

Password disimpan menggunakan PBKDF2 hash. Gunakan environment variable/JVM properties untuk kredensial jika project dipublikasikan. Jangan unggah password database.
