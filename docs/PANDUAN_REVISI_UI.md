# Panduan Penerapan Desain Stitch ke Java Swing

## Sumber desain

Referensi visual diambil dari ZIP Google Stitch yang diberikan, termasuk dokumen `smart_lost_found_design_system.md`, logo, ilustrasi beranda, dan susunan halaman pengguna/admin.

Design tokens utama:

- Navy: `#17324D`
- Secondary Navy: `#24445F`
- Teal: `#11998E`
- Dark Teal: `#087F78`
- Background utama: `#F0F8F3` (mint terang)
- Background section: `#F7FBF8`
- Surface subtle: `#ECF4EF`
- Surface: `#FFFFFF`
- Text: `#1F2937`
- Secondary Text: `#64748B`
- Border: `#DEE9E2`
- Success: `#188A66`
- Warning: `#E6A23C`
- Danger: `#D95D5D`

## Pemetaan Stitch ke Swing

| Elemen desain | Implementasi Swing |
|---|---|
| Navbar horizontal | JPanel dan JButton pada `DashboardFrame` / `LandingFrame` |
| Popup login/registrasi | `AuthDialog` (JDialog + CardLayout) |
| Hero beranda | `LandingFrame` dan aset ilustrasi Stitch |
| Statistik dashboard | Panel kartu pada `DashboardFrame` |
| Tabel laporan | JTable + TableModel + JScrollPane |
| Form laporan | JTextField, JComboBox, JTextArea, JFileChooser |
| Badge status | Renderer kolom tabel dengan warna status semantik |
| Empty state | JLabel pada area tabel ketika hasil kosong |
| Logo dan ilustrasi | `src/main/resources/assets/` |

## File utama yang direvisi

### Diganti / diperbarui

- `src/main/java/id/unsil/lostfound/App.java` — titik masuk membuka LandingFrame.
- `src/main/java/id/unsil/lostfound/config/DatabaseConnection.java` — konfigurasi koneksi dipusatkan dan bisa diisi melalui konstanta, JVM property, atau environment variable.
- `src/main/java/id/unsil/lostfound/ui/UiStyle.java` — warna, font, tombol, card, input, tabel, badge, dan helper tampilan.
- `src/main/java/id/unsil/lostfound/ui/DashboardFrame.java` — navigasi sidebar diganti navbar horizontal; halaman pengguna dan admin tetap menggunakan controller yang sama.
- `src/main/java/id/unsil/lostfound/ui/LoginFrame.java` — dipertahankan sebagai wrapper kompatibilitas yang membuka LandingFrame.

### Ditambahkan

- `src/main/java/id/unsil/lostfound/ui/LandingFrame.java` — beranda publik.
- `src/main/java/id/unsil/lostfound/ui/AuthDialog.java` — modal login dan registrasi.
- `src/main/resources/assets/logo-smart-lost-found.png` — logo hasil ekstraksi ZIP Stitch.
- `src/main/resources/assets/hero-lost-found.png` — ilustrasi beranda hasil ekstraksi ZIP Stitch.

## Perubahan alur antarmuka

1. Saat aplikasi dibuka, `App` menampilkan `LandingFrame`.
2. Tombol Masuk/Daftar membuka `AuthDialog`.
3. `AuthDialog` memanggil `AuthController` yang sudah ada.
4. Jika login berhasil, `DashboardFrame` dibuka dengan objek `Pengguna` hasil autentikasi.
5. `DashboardFrame` menampilkan menu berdasarkan `currentUser.isAdmin()`.
6. Seluruh operasi data tetap melewati controller dan DAO lama.
7. Logout menutup sesi tampilan dan mengembalikan pengguna ke LandingFrame.

## Batas perubahan

Perubahan ini berfokus pada antarmuka dan cara pengguna mengakses fitur. Class model, controller, DAO, algoritma pencocokan, nilai status, dan schema MySQL dipertahankan. Tidak ada data contoh yang ditanamkan pada tabel atau form. `database/schema.sql` tetap menjadi sumber pembuatan database lokal.


## Penyempurnaan visual lanjutan

Pembaruan tahap kedua berdasarkan hasil uji tampilan:

- Mengganti latar biru-keabu-abuan dengan mint terang (`#F0F8F3`) dan menjaga kartu tetap putih agar kontras teks tetap baik.
- Navbar Beranda/Cara Kerja sekarang mengubah garis indikator berdasarkan tombol yang dipilih dan posisi scroll. Perpindahan section menggunakan animasi scroll singkat.
- Kartu tiga langkah pada bagian Cara Kerja menggunakan alignment tengah yang konsisten untuk nomor, judul, dan uraian.
- Seluruh judul dan subtitle halaman workspace dipusatkan melalui helper `UiStyle.pageHeader()`, sehingga berlaku pada Dashboard, Cari Barang, Buat Laporan, Riwayat, Klaim, Notifikasi, dan halaman admin.
- Header login/registrasi dipusatkan; judul dan subtitle popup rata tengah, sedangkan label input tetap rata kiri supaya formulir mudah dipindai.
- Saat popup autentikasi terbuka, latar jendela pemilik ditangkap, diberi Gaussian blur dan lapisan mint transparan; glass pane dipulihkan setelah popup ditutup.

File yang diperbarui pada tahap ini: `ui/UiStyle.java`, `ui/LandingFrame.java`, `ui/AuthDialog.java`, dan `ui/DashboardFrame.java`.
