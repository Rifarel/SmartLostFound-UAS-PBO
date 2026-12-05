# DESAIN IMPLEMENTASI — SMART LOST AND FOUND

## 1. Arsitektur

Aplikasi memakai pemisahan tanggung jawab sederhana berdasarkan MVC dan DAO:

- **Model:** objek domain dan representasi data (`Pengguna`, `LaporanBarang`, `Barang`, `Kategori`, `Lokasi`, `PengajuanKlaim`, dan lainnya).
- **View:** `LandingFrame`, `AuthDialog`, `DashboardFrame`, dan `UiStyle` menggunakan Java Swing. `LoginFrame` dipertahankan sebagai wrapper kompatibilitas.
- **Controller:** `AuthController`, `ReportController`, `ClaimController` mengatur validasi dan alur use case.
- **DAO:** `UserDAO`, `ReportDAO`, `MatchDAO`, `NotificationDAO`, `ClaimDAO` menjalankan query MySQL dengan JDBC `PreparedStatement`.
- **Config:** `DatabaseConnection` menyediakan koneksi database.

Alur data umum:

```text
Pengguna/Admin
      |
      v
Java Swing View
      |
      v
Controller (validasi + aturan proses)
      |
      v
DAO (PreparedStatement / JDBC)
      |
      v
MySQL: smart_lost_found
```

## 2. Kesesuaian kelas dengan OOA/OOD

| Kelas konseptual/desain | Implementasi | Tanggung jawab |
|---|---|---|
| Pengguna | `model/Pengguna.java` | Data akun dan role pengguna. |
| Admin | `model/Admin.java` | Turunan Pengguna dengan hak administrasi. |
| LaporanBarang | `model/LaporanBarang.java` | Abstraksi data umum laporan. |
| LaporanKehilangan | `model/LaporanKehilangan.java` | Implementasi laporan kehilangan. |
| LaporanPenemuan | `model/LaporanPenemuan.java` | Implementasi laporan penemuan. |
| Barang | `model/Barang.java` | Data identitas dan karakteristik barang. |
| Kategori | `model/Kategori.java` | Kategori barang. |
| Lokasi | `model/Lokasi.java` | Lokasi kejadian. |
| HasilPencocokan | `model/HasilPencocokan.java` | Data hasil pencocokan dua laporan. |
| Notifikasi | `model/Notifikasi.java` | Pemberitahuan kepada pengguna. |
| PengajuanKlaim | `model/PengajuanKlaim.java` | Data klaim kepemilikan. |
| Verifikasi | `model/Verifikasi.java` | Catatan hasil pemeriksaan admin. |

## 3. Pemetaan prinsip PBO

1. **Encapsulation:** atribut model menggunakan `private`; akses dilakukan melalui getter/setter yang disediakan.
2. **Inheritance:** `Admin extends Pengguna`, sedangkan `LaporanKehilangan` dan `LaporanPenemuan` mewarisi `LaporanBarang`.
3. **Polymorphism:** `tampilkanInformasi()` dideklarasikan abstract pada `LaporanBarang` dan di-override berbeda pada dua kelas turunannya. Halaman detail mengakses method tersebut melalui referensi `LaporanBarang`.
4. **Abstraction:** `LaporanBarang` merupakan abstract class yang menggeneralisasi data laporan tanpa membuat objek laporan generik secara langsung.
5. **Association/Composition:** `DashboardFrame` memiliki controller; controller memiliki DAO yang menjadi komponen pendukung proses aplikasi. Laporan berelasi dengan pengguna, barang, dan lokasi melalui foreign key database.
6. **Collection:** `List`, `ArrayList`, dan `HashSet` dipakai untuk daftar laporan, klaim, notifikasi, serta token pencocokan.
7. **Exception Handling:** operasi JDBC memakai `try-with-resources`; error SQL diteruskan ke controller/view dan transaksi dibatalkan (`rollback`) bila proses penyimpanan/verifikasi gagal.
8. **Constructor:** seluruh objek model dibuat melalui constructor untuk menginisialisasi keadaan awal objek.

## 4. Rancangan antarmuka

- **Beranda publik:** navbar horizontal, hero section, ilustrasi, bagian Cara Kerja, dan footer. Latar menggunakan warna mint terang dengan kartu putih sebagai permukaan konten.
- **Navigasi beranda:** tombol Beranda dan Cara Kerja memakai indikator aktif yang berpindah mengikuti pilihan serta posisi scroll pengguna.
- **Login/Registrasi:** ditampilkan sebagai popup modal di tengah jendela. Judul dan subtitle rata tengah, sedangkan label isian tetap rata kiri agar formulir mudah dipindai. Latar jendela diberi efek Gaussian blur dan veil transparan ketika popup terbuka.
- **Dashboard:** navbar horizontal di bagian atas, judul dan subtitle halaman rata tengah, kartu ringkasan, serta area konten.
- **Cari Barang/Kelola Laporan:** field pencarian, filter jenis, tabel laporan, detail, dan aksi klaim atau pengubahan status. Judul halaman dipusatkan.
- **Buat Laporan:** form jenis laporan, nama barang, kategori, ciri-ciri, lokasi, waktu kejadian, deskripsi, dan path foto opsional. Judul halaman dipusatkan.
- **Riwayat, Notifikasi, dan Klaim:** tabel status dan aksi terkait, dengan judul serta subtitle terpusat.
- **Kelola Pengguna:** tabel akun terdaftar, hanya tampil untuk admin; judul halaman dipusatkan.

## 5. Rancangan pencocokan

Sistem menggunakan heuristic scoring dengan total maksimal 100:

| Komponen | Bobot maksimum |
|---|---:|
| Kategori sama | 25 |
| Kemiripan token nama barang | 25 |
| Kemiripan token ciri-ciri + deskripsi | 25 |
| Kemiripan lokasi | 15 |
| Kedekatan waktu kejadian | 10 |
| **Total** | **100** |

Pasangan dengan skor minimal 48 disimpan sebagai kemungkinan kecocokan. Skor bukan bukti kepemilikan dan tidak otomatis mengubah status laporan menjadi selesai. Admin tetap memeriksa klaim.

## 6. Kesesuaian database

Nama database `smart_lost_found`; tabel mengikuti rancangan OOD: `pengguna`, `kategori`, `lokasi`, `barang`, `laporan`, `pencocokan`, `notifikasi`, `pengajuan_klaim`, dan `verifikasi`.

Catatan implementasi: `notifikasi.id_pencocokan` nullable agar tabel notifikasi yang sama juga bisa menyimpan pemberitahuan hasil verifikasi klaim, sesuai alur Sequence Diagram verifikasi. Foto disimpan sebagai path lokal pada kolom `foto`, bukan sebagai binary data.
