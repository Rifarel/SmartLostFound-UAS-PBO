# Rencana Pengujian Aplikasi

Pengujian berikut dapat dipakai untuk BAB V laporan UAS. Catat hasil aktual (Berhasil/Gagal), tanggal, dan bukti screenshot setelah dijalankan pada komputer dengan XAMPP.

| ID | Skenario | Langkah uji | Hasil yang diharapkan |
|---|---|---|---|
| TC-01 | Registrasi akun valid | Isi nama, email valid, password minimal 8 karakter, lalu daftar. | Akun tersimpan di tabel `pengguna` dengan role `PENGGUNA`; password tersimpan sebagai hash. |
| TC-02 | Registrasi email duplikat | Daftarkan email yang sudah terdaftar. | Database menolak duplikasi dan aplikasi menampilkan pesan kesalahan. |
| TC-03 | Login berhasil | Masukkan email dan password yang benar. | Popup tertutup dan pengguna masuk ke dashboard dengan navbar sesuai role. |
| TC-04 | Login gagal | Masukkan email atau password yang salah. | Aplikasi menolak login dan tidak membuka dashboard. |
| TC-05 | Validasi laporan tidak lengkap | Buka halaman Buat Laporan, kosongkan salah satu field wajib, lalu simpan. | Laporan tidak disimpan dan pesan validasi ditampilkan. |
| TC-06 | Membuat laporan kehilangan | Isi seluruh data laporan dengan jenis `KEHILANGAN`, lalu simpan. | Data tersimpan pada tabel `barang` dan `laporan`, serta muncul di riwayat pengguna. |
| TC-07 | Membuat laporan penemuan | Pengguna lain membuat laporan `PENEMUAN` dengan data pembanding. | Data penemuan tersimpan dan service pencocokan otomatis dijalankan. |
| TC-08 | Pencocokan berpotensi cocok | Buat laporan hilang dan ditemukan dengan kategori, nama/ciri, lokasi, serta waktu serupa. | Pasangan dengan skor minimal 48 disimpan di `pencocokan`; notifikasi dibuat bagi pemilik laporan. |
| TC-09 | Data tidak mencapai ambang pencocokan | Buat laporan dengan kategori atau karakteristik yang berbeda jauh. | Laporan tetap tersimpan, tetapi pasangan tidak ditambahkan bila skor di bawah 48. |
| TC-10 | Pengajuan klaim valid | Pengguna mengajukan klaim pada laporan `PENEMUAN` milik pengguna lain dan mengisi bukti. | Klaim tersimpan dengan status `MENUNGGU` dan terlihat oleh admin. |
| TC-11 | Klaim tidak valid | Coba mengklaim laporan kehilangan, laporan milik sendiri, atau mengirim bukti kosong. | Pengajuan ditolak oleh validasi dan tidak tersimpan. |
| TC-12 | Verifikasi klaim disetujui | Admin memilih klaim dan menekan Setujui. | Hasil tercatat pada `verifikasi`, klaim menjadi `DISETUJUI`, laporan menjadi `SELESAI`, pengguna menerima notifikasi. |
| TC-13 | Verifikasi klaim ditolak / bukti tambahan | Admin memilih Tolak atau Minta bukti tambahan. | Status klaim berubah sesuai keputusan, catatan tersimpan, pengguna menerima notifikasi. |
| TC-14 | Pengelolaan status laporan | Admin mengubah status laporan menjadi `DALAM_PROSES` atau `DIBATALKAN`. | Status pada database berubah dan tampil pada tabel laporan. |
| TC-15 | Pembatasan menu admin | Login sebagai pengguna biasa, lalu periksa navbar atas. | Menu Kelola Laporan, Kelola Pengguna, dan Verifikasi Klaim tidak ditampilkan; menu pengguna biasa yang relevan muncul sebagai gantinya. |

**Catatan pelaksanaan:** TC-08 perlu menggunakan dua akun pengguna yang berbeda. Matching menggunakan token similarity dan bobot heuristik; jangan menyimpulkan semua pasangan yang mirip pasti mencapai ambang 48. Periksa nilai aktual pada tabel `pencocokan`.
