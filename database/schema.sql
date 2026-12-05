-- phpMyAdmin SQL Dump
-- version 5.2.1
-- https://www.phpmyadmin.net/
--
-- Host: 127.0.0.1
-- Generation Time: Dec 05, 2026 at 03:47 PM
-- Server version: 10.4.32-MariaDB
-- PHP Version: 8.2.12

SET FOREIGN_KEY_CHECKS=0;
SET SQL_MODE = "NO_AUTO_VALUE_ON_ZERO";
START TRANSACTION;
SET time_zone = "+00:00";


/*!40101 SET @OLD_CHARACTER_SET_CLIENT=@@CHARACTER_SET_CLIENT */;
/*!40101 SET @OLD_CHARACTER_SET_RESULTS=@@CHARACTER_SET_RESULTS */;
/*!40101 SET @OLD_COLLATION_CONNECTION=@@COLLATION_CONNECTION */;
/*!40101 SET NAMES utf8mb4 */;

--
-- Database: `smart_lost_found`
--
CREATE DATABASE IF NOT EXISTS `smart_lost_found` DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
USE `smart_lost_found`;

-- --------------------------------------------------------

--
-- Table structure for table `barang`
--

DROP TABLE IF EXISTS `barang`;
CREATE TABLE `barang` (
  `id_barang` int(11) NOT NULL,
  `nama_barang` varchar(120) NOT NULL,
  `ciri_ciri` text NOT NULL,
  `id_kategori` int(11) NOT NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

--
-- Dumping data for table `barang`
--

INSERT INTO `barang` (`id_barang`, `nama_barang`, `ciri_ciri`, `id_kategori`) VALUES
(1, 'Iphone 18 Pro Max Burgundy Cicil 24Bulan bunga 0% anti riba', 'Warna burgundy, wallpaper kopdes ', 1);

-- --------------------------------------------------------

--
-- Table structure for table `kategori`
--

DROP TABLE IF EXISTS `kategori`;
CREATE TABLE `kategori` (
  `id_kategori` int(11) NOT NULL,
  `nama_kategori` varchar(80) NOT NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

--
-- Dumping data for table `kategori`
--

INSERT INTO `kategori` (`id_kategori`, `nama_kategori`) VALUES
(4, 'Aksesoris'),
(2, 'Dokumen'),
(1, 'Elektronik'),
(6, 'Kunci'),
(7, 'Lainnya'),
(5, 'Pakaian'),
(3, 'Tas');

-- --------------------------------------------------------

--
-- Table structure for table `laporan`
--

DROP TABLE IF EXISTS `laporan`;
CREATE TABLE `laporan` (
  `id_laporan` int(11) NOT NULL,
  `id_pengguna` int(11) NOT NULL,
  `id_barang` int(11) NOT NULL,
  `id_lokasi` int(11) NOT NULL,
  `jenis_laporan` enum('KEHILANGAN','PENEMUAN') NOT NULL,
  `tanggal_laporan` datetime NOT NULL DEFAULT current_timestamp(),
  `waktu_kejadian` datetime NOT NULL,
  `deskripsi` text DEFAULT NULL,
  `foto` varchar(500) DEFAULT NULL,
  `status` enum('AKTIF','DALAM_PROSES','SELESAI','DIBATALKAN') NOT NULL DEFAULT 'AKTIF'
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

--
-- Dumping data for table `laporan`
--

INSERT INTO `laporan` (`id_laporan`, `id_pengguna`, `id_barang`, `id_lokasi`, `jenis_laporan`, `tanggal_laporan`, `waktu_kejadian`, `deskripsi`, `foto`, `status`) VALUES
(1, 4, 1, 1, 'KEHILANGAN', '2026-12-05 21:41:54', '2026-12-05 15:40:54', 'tolong kembalikan karena belum lunas, cicilan 0% hubungi admin', 'burgundy', 'AKTIF');

-- --------------------------------------------------------

--
-- Table structure for table `lokasi`
--

DROP TABLE IF EXISTS `lokasi`;
CREATE TABLE `lokasi` (
  `id_lokasi` int(11) NOT NULL,
  `nama_lokasi` varchar(150) NOT NULL,
  `keterangan` varchar(255) DEFAULT NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

--
-- Dumping data for table `lokasi`
--

INSERT INTO `lokasi` (`id_lokasi`, `nama_lokasi`, `keterangan`) VALUES
(1, 'Unsil dua tercinta', 'di sekitar parkiran lantai 2 ');

-- --------------------------------------------------------

--
-- Table structure for table `notifikasi`
--

DROP TABLE IF EXISTS `notifikasi`;
CREATE TABLE `notifikasi` (
  `id_notifikasi` int(11) NOT NULL,
  `id_pengguna` int(11) NOT NULL,
  `id_pencocokan` int(11) DEFAULT NULL,
  `isi_notifikasi` varchar(500) NOT NULL,
  `tanggal_notifikasi` datetime NOT NULL DEFAULT current_timestamp(),
  `status` enum('BELUM_DIBACA','DIBACA') NOT NULL DEFAULT 'BELUM_DIBACA'
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- --------------------------------------------------------

--
-- Table structure for table `pencocokan`
--

DROP TABLE IF EXISTS `pencocokan`;
CREATE TABLE `pencocokan` (
  `id_pencocokan` int(11) NOT NULL,
  `id_laporan_hilang` int(11) NOT NULL,
  `id_laporan_ditemukan` int(11) NOT NULL,
  `tingkat_kecocokan` decimal(5,2) NOT NULL,
  `tanggal_pencocokan` datetime NOT NULL DEFAULT current_timestamp()
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- --------------------------------------------------------

--
-- Table structure for table `pengajuan_klaim`
--

DROP TABLE IF EXISTS `pengajuan_klaim`;
CREATE TABLE `pengajuan_klaim` (
  `id_klaim` int(11) NOT NULL,
  `id_pengguna` int(11) NOT NULL,
  `id_laporan` int(11) NOT NULL,
  `bukti_kepemilikan` text NOT NULL,
  `tanggal_pengajuan` datetime NOT NULL DEFAULT current_timestamp(),
  `status` enum('MENUNGGU','BUTUH_BUKTI','DISETUJUI','DITOLAK') NOT NULL DEFAULT 'MENUNGGU'
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- --------------------------------------------------------

--
-- Table structure for table `pengguna`
--

DROP TABLE IF EXISTS `pengguna`;
CREATE TABLE `pengguna` (
  `id_pengguna` int(11) NOT NULL,
  `nama` varchar(100) NOT NULL,
  `email` varchar(120) NOT NULL,
  `password_hash` varchar(255) NOT NULL,
  `no_telepon` varchar(25) DEFAULT NULL,
  `role` enum('PENGGUNA','ADMIN') NOT NULL DEFAULT 'PENGGUNA',
  `dibuat_pada` timestamp NOT NULL DEFAULT current_timestamp()
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

--
-- Dumping data for table `pengguna`
--

INSERT INTO `pengguna` (`id_pengguna`, `nama`, `email`, `password_hash`, `no_telepon`, `role`, `dibuat_pada`) VALUES
(1, 'Rangga Rachman ', 'rangga78@gmail.com', '12345678', '089522249821', 'PENGGUNA', '2026-12-05 14:33:52'),
(3, 'Admin Judol', 'akucintauang@gmail.com', '12345678', '089523324566', 'ADMIN', '2026-12-05 14:36:25'),
(4, 'Osama Bin Laiden', 'akucinta@gmail.com', '12345678', '088154699874', 'PENGGUNA', '2026-12-05 14:37:19');

-- --------------------------------------------------------

--
-- Table structure for table `verifikasi`
--

DROP TABLE IF EXISTS `verifikasi`;
CREATE TABLE `verifikasi` (
  `id_verifikasi` int(11) NOT NULL,
  `id_klaim` int(11) NOT NULL,
  `id_admin` int(11) NOT NULL,
  `tanggal_verifikasi` datetime NOT NULL DEFAULT current_timestamp(),
  `hasil` enum('DISETUJUI','DITOLAK','BUTUH_BUKTI') NOT NULL,
  `keterangan` text DEFAULT NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

--
-- Indexes for dumped tables
--

--
-- Indexes for table `barang`
--
ALTER TABLE `barang`
  ADD PRIMARY KEY (`id_barang`),
  ADD KEY `fk_barang_kategori` (`id_kategori`);

--
-- Indexes for table `kategori`
--
ALTER TABLE `kategori`
  ADD PRIMARY KEY (`id_kategori`),
  ADD UNIQUE KEY `nama_kategori` (`nama_kategori`);

--
-- Indexes for table `laporan`
--
ALTER TABLE `laporan`
  ADD PRIMARY KEY (`id_laporan`),
  ADD KEY `fk_laporan_pengguna` (`id_pengguna`),
  ADD KEY `fk_laporan_barang` (`id_barang`),
  ADD KEY `fk_laporan_lokasi` (`id_lokasi`),
  ADD KEY `idx_laporan_jenis_status` (`jenis_laporan`,`status`),
  ADD KEY `idx_laporan_waktu` (`waktu_kejadian`);

--
-- Indexes for table `lokasi`
--
ALTER TABLE `lokasi`
  ADD PRIMARY KEY (`id_lokasi`),
  ADD UNIQUE KEY `nama_lokasi` (`nama_lokasi`);

--
-- Indexes for table `notifikasi`
--
ALTER TABLE `notifikasi`
  ADD PRIMARY KEY (`id_notifikasi`),
  ADD KEY `fk_notifikasi_match` (`id_pencocokan`),
  ADD KEY `idx_notif_user` (`id_pengguna`,`status`);

--
-- Indexes for table `pencocokan`
--
ALTER TABLE `pencocokan`
  ADD PRIMARY KEY (`id_pencocokan`),
  ADD UNIQUE KEY `uq_pair_match` (`id_laporan_hilang`,`id_laporan_ditemukan`),
  ADD KEY `fk_match_found` (`id_laporan_ditemukan`),
  ADD KEY `idx_match_score` (`tingkat_kecocokan`);

--
-- Indexes for table `pengajuan_klaim`
--
ALTER TABLE `pengajuan_klaim`
  ADD PRIMARY KEY (`id_klaim`),
  ADD KEY `fk_klaim_pengguna` (`id_pengguna`),
  ADD KEY `fk_klaim_laporan` (`id_laporan`),
  ADD KEY `idx_klaim_status` (`status`);

--
-- Indexes for table `pengguna`
--
ALTER TABLE `pengguna`
  ADD PRIMARY KEY (`id_pengguna`),
  ADD UNIQUE KEY `email` (`email`);

--
-- Indexes for table `verifikasi`
--
ALTER TABLE `verifikasi`
  ADD PRIMARY KEY (`id_verifikasi`),
  ADD KEY `fk_verifikasi_klaim` (`id_klaim`),
  ADD KEY `fk_verifikasi_admin` (`id_admin`);

--
-- AUTO_INCREMENT for dumped tables
--

--
-- AUTO_INCREMENT for table `barang`
--
ALTER TABLE `barang`
  MODIFY `id_barang` int(11) NOT NULL AUTO_INCREMENT, AUTO_INCREMENT=2;

--
-- AUTO_INCREMENT for table `kategori`
--
ALTER TABLE `kategori`
  MODIFY `id_kategori` int(11) NOT NULL AUTO_INCREMENT, AUTO_INCREMENT=8;

--
-- AUTO_INCREMENT for table `laporan`
--
ALTER TABLE `laporan`
  MODIFY `id_laporan` int(11) NOT NULL AUTO_INCREMENT, AUTO_INCREMENT=2;

--
-- AUTO_INCREMENT for table `lokasi`
--
ALTER TABLE `lokasi`
  MODIFY `id_lokasi` int(11) NOT NULL AUTO_INCREMENT, AUTO_INCREMENT=2;

--
-- AUTO_INCREMENT for table `notifikasi`
--
ALTER TABLE `notifikasi`
  MODIFY `id_notifikasi` int(11) NOT NULL AUTO_INCREMENT;

--
-- AUTO_INCREMENT for table `pencocokan`
--
ALTER TABLE `pencocokan`
  MODIFY `id_pencocokan` int(11) NOT NULL AUTO_INCREMENT;

--
-- AUTO_INCREMENT for table `pengajuan_klaim`
--
ALTER TABLE `pengajuan_klaim`
  MODIFY `id_klaim` int(11) NOT NULL AUTO_INCREMENT;

--
-- AUTO_INCREMENT for table `pengguna`
--
ALTER TABLE `pengguna`
  MODIFY `id_pengguna` int(11) NOT NULL AUTO_INCREMENT, AUTO_INCREMENT=5;

--
-- AUTO_INCREMENT for table `verifikasi`
--
ALTER TABLE `verifikasi`
  MODIFY `id_verifikasi` int(11) NOT NULL AUTO_INCREMENT;

--
-- Constraints for dumped tables
--

--
-- Constraints for table `barang`
--
ALTER TABLE `barang`
  ADD CONSTRAINT `fk_barang_kategori` FOREIGN KEY (`id_kategori`) REFERENCES `kategori` (`id_kategori`) ON UPDATE CASCADE;

--
-- Constraints for table `laporan`
--
ALTER TABLE `laporan`
  ADD CONSTRAINT `fk_laporan_barang` FOREIGN KEY (`id_barang`) REFERENCES `barang` (`id_barang`) ON UPDATE CASCADE,
  ADD CONSTRAINT `fk_laporan_lokasi` FOREIGN KEY (`id_lokasi`) REFERENCES `lokasi` (`id_lokasi`) ON UPDATE CASCADE,
  ADD CONSTRAINT `fk_laporan_pengguna` FOREIGN KEY (`id_pengguna`) REFERENCES `pengguna` (`id_pengguna`) ON UPDATE CASCADE;

--
-- Constraints for table `notifikasi`
--
ALTER TABLE `notifikasi`
  ADD CONSTRAINT `fk_notifikasi_match` FOREIGN KEY (`id_pencocokan`) REFERENCES `pencocokan` (`id_pencocokan`) ON DELETE CASCADE ON UPDATE CASCADE,
  ADD CONSTRAINT `fk_notifikasi_pengguna` FOREIGN KEY (`id_pengguna`) REFERENCES `pengguna` (`id_pengguna`) ON DELETE CASCADE ON UPDATE CASCADE;

--
-- Constraints for table `pencocokan`
--
ALTER TABLE `pencocokan`
  ADD CONSTRAINT `fk_match_found` FOREIGN KEY (`id_laporan_ditemukan`) REFERENCES `laporan` (`id_laporan`) ON DELETE CASCADE ON UPDATE CASCADE,
  ADD CONSTRAINT `fk_match_lost` FOREIGN KEY (`id_laporan_hilang`) REFERENCES `laporan` (`id_laporan`) ON DELETE CASCADE ON UPDATE CASCADE;

--
-- Constraints for table `pengajuan_klaim`
--
ALTER TABLE `pengajuan_klaim`
  ADD CONSTRAINT `fk_klaim_laporan` FOREIGN KEY (`id_laporan`) REFERENCES `laporan` (`id_laporan`) ON UPDATE CASCADE,
  ADD CONSTRAINT `fk_klaim_pengguna` FOREIGN KEY (`id_pengguna`) REFERENCES `pengguna` (`id_pengguna`) ON UPDATE CASCADE;

--
-- Constraints for table `verifikasi`
--
ALTER TABLE `verifikasi`
  ADD CONSTRAINT `fk_verifikasi_admin` FOREIGN KEY (`id_admin`) REFERENCES `pengguna` (`id_pengguna`) ON UPDATE CASCADE,
  ADD CONSTRAINT `fk_verifikasi_klaim` FOREIGN KEY (`id_klaim`) REFERENCES `pengajuan_klaim` (`id_klaim`) ON DELETE CASCADE ON UPDATE CASCADE;
SET FOREIGN_KEY_CHECKS=1;
COMMIT;

/*!40101 SET CHARACTER_SET_CLIENT=@OLD_CHARACTER_SET_CLIENT */;
/*!40101 SET CHARACTER_SET_RESULTS=@OLD_CHARACTER_SET_RESULTS */;
/*!40101 SET COLLATION_CONNECTION=@OLD_COLLATION_CONNECTION */;
