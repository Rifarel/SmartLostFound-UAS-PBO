CREATE DATABASE IF NOT EXISTS smart_lost_found
  CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
USE smart_lost_found;

CREATE TABLE IF NOT EXISTS pengguna (
    id_pengguna INT AUTO_INCREMENT PRIMARY KEY,
    nama VARCHAR(100) NOT NULL,
    email VARCHAR(120) NOT NULL UNIQUE,
    password_hash VARCHAR(255) NOT NULL,
    no_telepon VARCHAR(25),
    role ENUM('PENGGUNA','ADMIN') NOT NULL DEFAULT 'PENGGUNA',
    dibuat_pada TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP
) ENGINE=InnoDB;

CREATE TABLE IF NOT EXISTS kategori (
    id_kategori INT AUTO_INCREMENT PRIMARY KEY,
    nama_kategori VARCHAR(80) NOT NULL UNIQUE
) ENGINE=InnoDB;

CREATE TABLE IF NOT EXISTS lokasi (
    id_lokasi INT AUTO_INCREMENT PRIMARY KEY,
    nama_lokasi VARCHAR(150) NOT NULL UNIQUE,
    keterangan VARCHAR(255)
) ENGINE=InnoDB;

CREATE TABLE IF NOT EXISTS barang (
    id_barang INT AUTO_INCREMENT PRIMARY KEY,
    nama_barang VARCHAR(120) NOT NULL,
    ciri_ciri TEXT NOT NULL,
    id_kategori INT NOT NULL,
    CONSTRAINT fk_barang_kategori FOREIGN KEY (id_kategori)
        REFERENCES kategori(id_kategori) ON UPDATE CASCADE ON DELETE RESTRICT
) ENGINE=InnoDB;

CREATE TABLE IF NOT EXISTS laporan (
    id_laporan INT AUTO_INCREMENT PRIMARY KEY,
    id_pengguna INT NOT NULL,
    id_barang INT NOT NULL,
    id_lokasi INT NOT NULL,
    jenis_laporan ENUM('KEHILANGAN','PENEMUAN') NOT NULL,
    tanggal_laporan DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    waktu_kejadian DATETIME NOT NULL,
    deskripsi TEXT,
    foto VARCHAR(500),
    status ENUM('AKTIF','DALAM_PROSES','SELESAI','DIBATALKAN') NOT NULL DEFAULT 'AKTIF',
    CONSTRAINT fk_laporan_pengguna FOREIGN KEY (id_pengguna)
        REFERENCES pengguna(id_pengguna) ON UPDATE CASCADE ON DELETE RESTRICT,
    CONSTRAINT fk_laporan_barang FOREIGN KEY (id_barang)
        REFERENCES barang(id_barang) ON UPDATE CASCADE ON DELETE RESTRICT,
    CONSTRAINT fk_laporan_lokasi FOREIGN KEY (id_lokasi)
        REFERENCES lokasi(id_lokasi) ON UPDATE CASCADE ON DELETE RESTRICT,
    INDEX idx_laporan_jenis_status (jenis_laporan, status),
    INDEX idx_laporan_waktu (waktu_kejadian)
) ENGINE=InnoDB;

CREATE TABLE IF NOT EXISTS pencocokan (
    id_pencocokan INT AUTO_INCREMENT PRIMARY KEY,
    id_laporan_hilang INT NOT NULL,
    id_laporan_ditemukan INT NOT NULL,
    tingkat_kecocokan DECIMAL(5,2) NOT NULL,
    tanggal_pencocokan DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_match_lost FOREIGN KEY (id_laporan_hilang)
        REFERENCES laporan(id_laporan) ON UPDATE CASCADE ON DELETE CASCADE,
    CONSTRAINT fk_match_found FOREIGN KEY (id_laporan_ditemukan)
        REFERENCES laporan(id_laporan) ON UPDATE CASCADE ON DELETE CASCADE,
    CONSTRAINT uq_pair_match UNIQUE (id_laporan_hilang, id_laporan_ditemukan),
    INDEX idx_match_score (tingkat_kecocokan)
) ENGINE=InnoDB;

CREATE TABLE IF NOT EXISTS notifikasi (
    id_notifikasi INT AUTO_INCREMENT PRIMARY KEY,
    id_pengguna INT NOT NULL,
    id_pencocokan INT NULL,
    isi_notifikasi VARCHAR(500) NOT NULL,
    tanggal_notifikasi DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    status ENUM('BELUM_DIBACA','DIBACA') NOT NULL DEFAULT 'BELUM_DIBACA',
    CONSTRAINT fk_notifikasi_pengguna FOREIGN KEY (id_pengguna)
        REFERENCES pengguna(id_pengguna) ON UPDATE CASCADE ON DELETE CASCADE,
    CONSTRAINT fk_notifikasi_match FOREIGN KEY (id_pencocokan)
        REFERENCES pencocokan(id_pencocokan) ON UPDATE CASCADE ON DELETE CASCADE,
    INDEX idx_notif_user (id_pengguna, status)
) ENGINE=InnoDB;

CREATE TABLE IF NOT EXISTS pengajuan_klaim (
    id_klaim INT AUTO_INCREMENT PRIMARY KEY,
    id_pengguna INT NOT NULL,
    id_laporan INT NOT NULL,
    bukti_kepemilikan TEXT NOT NULL,
    tanggal_pengajuan DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    status ENUM('MENUNGGU','BUTUH_BUKTI','DISETUJUI','DITOLAK') NOT NULL DEFAULT 'MENUNGGU',
    CONSTRAINT fk_klaim_pengguna FOREIGN KEY (id_pengguna)
        REFERENCES pengguna(id_pengguna) ON UPDATE CASCADE ON DELETE RESTRICT,
    CONSTRAINT fk_klaim_laporan FOREIGN KEY (id_laporan)
        REFERENCES laporan(id_laporan) ON UPDATE CASCADE ON DELETE RESTRICT,
    INDEX idx_klaim_status (status)
) ENGINE=InnoDB;

CREATE TABLE IF NOT EXISTS verifikasi (
    id_verifikasi INT AUTO_INCREMENT PRIMARY KEY,
    id_klaim INT NOT NULL,
    id_admin INT NOT NULL,
    tanggal_verifikasi DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    hasil ENUM('DISETUJUI','DITOLAK','BUTUH_BUKTI') NOT NULL,
    keterangan TEXT,
    CONSTRAINT fk_verifikasi_klaim FOREIGN KEY (id_klaim)
        REFERENCES pengajuan_klaim(id_klaim) ON UPDATE CASCADE ON DELETE CASCADE,
    CONSTRAINT fk_verifikasi_admin FOREIGN KEY (id_admin)
        REFERENCES pengguna(id_pengguna) ON UPDATE CASCADE ON DELETE RESTRICT
) ENGINE=InnoDB;

INSERT IGNORE INTO kategori(nama_kategori) VALUES
('Elektronik'), ('Dokumen'), ('Tas'), ('Aksesoris'), ('Pakaian'), ('Kunci'), ('Lainnya');
