CREATE DATABASE IF NOT EXISTS `BloomSpace`
  DEFAULT CHARACTER SET utf8mb4
  DEFAULT COLLATE utf8mb4_general_ci;

USE `BloomSpace`;

SET FOREIGN_KEY_CHECKS = 0;

DROP TABLE IF EXISTS `memilih_bunga`;
DROP TABLE IF EXISTS `diberi_aksesoris`;
DROP TABLE IF EXISTS `memesan`;
DROP TABLE IF EXISTS `meminta_bunga`;
DROP TABLE IF EXISTS `meminta_warna`;
DROP TABLE IF EXISTS `pembayaran`;
DROP TABLE IF EXISTS `riwayat_pesanan`;
DROP TABLE IF EXISTS `detail_pesanan`;
DROP TABLE IF EXISTS `pesanan`;
DROP TABLE IF EXISTS `pesan_chat`;
DROP TABLE IF EXISTS `keranjang`;
DROP TABLE IF EXISTS `pengajuan_chat`;
DROP TABLE IF EXISTS `buket_jadi`;
DROP TABLE IF EXISTS `warna_pembungkus`;
DROP TABLE IF EXISTS `aksesoris`;
DROP TABLE IF EXISTS `pembungkus`;
DROP TABLE IF EXISTS `bunga`;
DROP TABLE IF EXISTS `promo`;
DROP TABLE IF EXISTS `admin`;
DROP TABLE IF EXISTS `user`;

SET FOREIGN_KEY_CHECKS = 1;

CREATE TABLE `user` (
  `id_user` INT NOT NULL AUTO_INCREMENT,
  `nama_user` VARCHAR(100) NOT NULL,
  `email` VARCHAR(100) NOT NULL,
  `password` VARCHAR(255) NOT NULL,
  `no_hp` VARCHAR(20) DEFAULT NULL,
  `alamat` TEXT DEFAULT NULL,
  PRIMARY KEY (`id_user`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;

CREATE TABLE `admin` (
  `id_admin` INT NOT NULL AUTO_INCREMENT,
  `nama_admin` VARCHAR(100) NOT NULL,
  `email` VARCHAR(100) NOT NULL,
  `password` VARCHAR(255) NOT NULL,
  `no_hp` VARCHAR(20) DEFAULT NULL,
  PRIMARY KEY (`id_admin`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;

CREATE TABLE `promo` (
  `id_promo` INT NOT NULL AUTO_INCREMENT,
  `id_admin` INT DEFAULT NULL,
  `kode_promo` VARCHAR(50) NOT NULL,
  `nama_promo` VARCHAR(100) NOT NULL,
  `jenis_diskon` VARCHAR(20) NOT NULL,
  `nilai_diskon` DECIMAL(12,2) NOT NULL DEFAULT 0.00,
  `min_pembelian` DECIMAL(12,2) NOT NULL DEFAULT 0.00,
  `maks_diskon` DECIMAL(12,2) DEFAULT NULL,
  `kuota` INT DEFAULT NULL,
  `tanggal_mulai` DATETIME NOT NULL,
  `tanggal_selesai` DATETIME NOT NULL,
  `status_promo` VARCHAR(30) NOT NULL DEFAULT 'aktif',
  PRIMARY KEY (`id_promo`),
  KEY `idx_promo_admin` (`id_admin`),
  CONSTRAINT `fk_promo_admin` FOREIGN KEY (`id_admin`) REFERENCES `admin` (`id_admin`) ON UPDATE CASCADE ON DELETE SET NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;

CREATE TABLE `bunga` (
  `id_bunga` INT NOT NULL AUTO_INCREMENT,
  `id_admin` INT DEFAULT NULL,
  `tipe_bunga` VARCHAR(100) NOT NULL,
  `warna_bunga` VARCHAR(50) NOT NULL,
  `harga_tangkai` DECIMAL(12,2) NOT NULL DEFAULT 0.00,
  `stok` INT NOT NULL DEFAULT 0,
  PRIMARY KEY (`id_bunga`),
  KEY `idx_bunga_admin` (`id_admin`),
  CONSTRAINT `fk_bunga_admin` FOREIGN KEY (`id_admin`) REFERENCES `admin` (`id_admin`) ON UPDATE CASCADE ON DELETE SET NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;

CREATE TABLE `pembungkus` (
  `id_pembungkus` INT NOT NULL AUTO_INCREMENT,
  `id_admin` INT DEFAULT NULL,
  `jenis_pembungkus` VARCHAR(100) NOT NULL,
  `harga` DECIMAL(12,2) NOT NULL DEFAULT 0.00,
  `stok` INT NOT NULL DEFAULT 0,
  PRIMARY KEY (`id_pembungkus`),
  KEY `idx_pembungkus_admin` (`id_admin`),
  CONSTRAINT `fk_pembungkus_admin` FOREIGN KEY (`id_admin`) REFERENCES `admin` (`id_admin`) ON UPDATE CASCADE ON DELETE SET NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;

CREATE TABLE `aksesoris` (
  `id_aksesoris` INT NOT NULL AUTO_INCREMENT,
  `id_admin` INT DEFAULT NULL,
  `nama_aksesoris` VARCHAR(100) NOT NULL,
  `kategori` VARCHAR(50) DEFAULT NULL,
  `harga` DECIMAL(12,2) NOT NULL DEFAULT 0.00,
  `stok` INT NOT NULL DEFAULT 0,
  PRIMARY KEY (`id_aksesoris`),
  KEY `idx_aksesoris_admin` (`id_admin`),
  CONSTRAINT `fk_aksesoris_admin` FOREIGN KEY (`id_admin`) REFERENCES `admin` (`id_admin`) ON UPDATE CASCADE ON DELETE SET NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;

CREATE TABLE `warna_pembungkus` (
  `id_warna` INT NOT NULL AUTO_INCREMENT,
  `nama_warna` VARCHAR(50) NOT NULL,
  `kode_warna` VARCHAR(30) DEFAULT NULL,
  `harga_tambahan` DECIMAL(12,2) NOT NULL DEFAULT 0.00,
  PRIMARY KEY (`id_warna`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;

CREATE TABLE `buket_jadi` (
  `id_buket` INT NOT NULL AUTO_INCREMENT,
  `id_admin` INT DEFAULT NULL,
  `nama_buket` VARCHAR(100) NOT NULL,
  `deskripsi` TEXT DEFAULT NULL,
  `harga` DECIMAL(12,2) NOT NULL DEFAULT 0.00,
  `stok` INT NOT NULL DEFAULT 0,
  PRIMARY KEY (`id_buket`),
  KEY `idx_buket_admin` (`id_admin`),
  CONSTRAINT `fk_buket_admin` FOREIGN KEY (`id_admin`) REFERENCES `admin` (`id_admin`) ON UPDATE CASCADE ON DELETE SET NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;

CREATE TABLE `pengajuan_chat` (
  `id_chat` INT NOT NULL AUTO_INCREMENT,
  `id_user` INT NOT NULL,
  `id_admin` INT DEFAULT NULL,
  `topik_chat` VARCHAR(150) NOT NULL,
  `tanggal_pengajuan` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
  `catatan_tambahan` TEXT DEFAULT NULL,
  `status_chat` VARCHAR(30) NOT NULL DEFAULT 'baru',
  PRIMARY KEY (`id_chat`),
  KEY `idx_pengajuan_chat_user` (`id_user`),
  KEY `idx_pengajuan_chat_admin` (`id_admin`),
  CONSTRAINT `fk_pengajuan_chat_user` FOREIGN KEY (`id_user`) REFERENCES `user` (`id_user`) ON UPDATE CASCADE ON DELETE CASCADE,
  CONSTRAINT `fk_pengajuan_chat_admin` FOREIGN KEY (`id_admin`) REFERENCES `admin` (`id_admin`) ON UPDATE CASCADE ON DELETE SET NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;

CREATE TABLE `pesan_chat` (
  `id_pesan_chat` INT NOT NULL AUTO_INCREMENT,
  `id_chat` INT NOT NULL,
  `isi_pesan` TEXT NOT NULL,
  `tipe_pengirim` VARCHAR(20) NOT NULL,
  `waktu_kirim` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
  `status_baca` TINYINT(1) NOT NULL DEFAULT 0,
  PRIMARY KEY (`id_pesan_chat`),
  KEY `idx_pesan_chat_pengajuan` (`id_chat`),
  CONSTRAINT `fk_pesan_chat_pengajuan` FOREIGN KEY (`id_chat`) REFERENCES `pengajuan_chat` (`id_chat`) ON UPDATE CASCADE ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;

CREATE TABLE `keranjang` (
  `id_keranjang` INT NOT NULL AUTO_INCREMENT,
  `id_user` INT NOT NULL,
  `id_promo` INT DEFAULT NULL,
  `tanggal_dibuat` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
  `jumlah_item` INT NOT NULL DEFAULT 0,
  `subtotal` DECIMAL(12,2) NOT NULL DEFAULT 0.00,
  `potongan_promo` DECIMAL(12,2) NOT NULL DEFAULT 0.00,
  `status_keranjang` VARCHAR(30) NOT NULL DEFAULT 'aktif',
  PRIMARY KEY (`id_keranjang`),
  UNIQUE KEY `uq_keranjang_user` (`id_user`),
  KEY `idx_keranjang_promo` (`id_promo`),
  CONSTRAINT `fk_keranjang_user` FOREIGN KEY (`id_user`) REFERENCES `user` (`id_user`) ON UPDATE CASCADE ON DELETE CASCADE,
  CONSTRAINT `fk_keranjang_promo` FOREIGN KEY (`id_promo`) REFERENCES `promo` (`id_promo`) ON UPDATE CASCADE ON DELETE SET NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;

CREATE TABLE `pesanan` (
  `id_pesanan` INT NOT NULL AUTO_INCREMENT,
  `id_user` INT NOT NULL,
  `id_admin` INT DEFAULT NULL,
  `id_keranjang` INT DEFAULT NULL,
  `id_chat` INT DEFAULT NULL,
  `id_promo` INT DEFAULT NULL,
  `id_pembungkus` INT DEFAULT NULL,
  `id_warna` INT DEFAULT NULL,
  `tanggal_pesan` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
  `kategori_pesanan` VARCHAR(50) NOT NULL,
  `total_harga` DECIMAL(12,2) NOT NULL DEFAULT 0.00,
  `status_pesanan` VARCHAR(30) NOT NULL DEFAULT 'menunggu',
  `catatan` TEXT DEFAULT NULL,
  `potongan_nominal` DECIMAL(12,2) NOT NULL DEFAULT 0.00,
  PRIMARY KEY (`id_pesanan`),
  UNIQUE KEY `uq_pesanan_keranjang` (`id_keranjang`),
  UNIQUE KEY `uq_pesanan_chat` (`id_chat`),
  KEY `idx_pesanan_user` (`id_user`),
  KEY `idx_pesanan_admin` (`id_admin`),
  KEY `idx_pesanan_promo` (`id_promo`),
  KEY `idx_pesanan_pembungkus` (`id_pembungkus`),
  KEY `idx_pesanan_warna` (`id_warna`),
  CONSTRAINT `fk_pesanan_user` FOREIGN KEY (`id_user`) REFERENCES `user` (`id_user`) ON UPDATE CASCADE ON DELETE RESTRICT,
  CONSTRAINT `fk_pesanan_admin` FOREIGN KEY (`id_admin`) REFERENCES `admin` (`id_admin`) ON UPDATE CASCADE ON DELETE SET NULL,
  CONSTRAINT `fk_pesanan_keranjang` FOREIGN KEY (`id_keranjang`) REFERENCES `keranjang` (`id_keranjang`) ON UPDATE CASCADE ON DELETE SET NULL,
  CONSTRAINT `fk_pesanan_chat` FOREIGN KEY (`id_chat`) REFERENCES `pengajuan_chat` (`id_chat`) ON UPDATE CASCADE ON DELETE SET NULL,
  CONSTRAINT `fk_pesanan_promo` FOREIGN KEY (`id_promo`) REFERENCES `promo` (`id_promo`) ON UPDATE CASCADE ON DELETE SET NULL,
  CONSTRAINT `fk_pesanan_pembungkus` FOREIGN KEY (`id_pembungkus`) REFERENCES `pembungkus` (`id_pembungkus`) ON UPDATE CASCADE ON DELETE SET NULL,
  CONSTRAINT `fk_pesanan_warna` FOREIGN KEY (`id_warna`) REFERENCES `warna_pembungkus` (`id_warna`) ON UPDATE CASCADE ON DELETE SET NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;

CREATE TABLE `detail_pesanan` (
  `id_detail` INT NOT NULL AUTO_INCREMENT,
  `id_pesanan` INT NOT NULL,
  `jenis_item` VARCHAR(30) NOT NULL,
  `nama_item` VARCHAR(100) NOT NULL,
  `jumlah` INT NOT NULL DEFAULT 1,
  `harga_satuan` DECIMAL(12,2) NOT NULL DEFAULT 0.00,
  `biaya_pembungkus` DECIMAL(12,2) NOT NULL DEFAULT 0.00,
  `biaya_aksesoris` DECIMAL(12,2) NOT NULL DEFAULT 0.00,
  `potongan_promo` DECIMAL(12,2) NOT NULL DEFAULT 0.00,
  `subtotal` DECIMAL(12,2) NOT NULL DEFAULT 0.00,
  PRIMARY KEY (`id_detail`),
  KEY `idx_detail_pesanan` (`id_pesanan`),
  CONSTRAINT `fk_detail_pesanan` FOREIGN KEY (`id_pesanan`) REFERENCES `pesanan` (`id_pesanan`) ON UPDATE CASCADE ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;

CREATE TABLE `riwayat_pesanan` (
  `id_riwayat` INT NOT NULL AUTO_INCREMENT,
  `id_pesanan` INT NOT NULL,
  `status_sebelumnya` VARCHAR(30) DEFAULT NULL,
  `status_terbaru` VARCHAR(30) NOT NULL,
  `kode_promo_snapshot` VARCHAR(50) DEFAULT NULL,
  `potongan_promo` DECIMAL(12,2) NOT NULL DEFAULT 0.00,
  `total_akhir` DECIMAL(12,2) NOT NULL DEFAULT 0.00,
  `waktu_perubahan` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
  `keterangan` TEXT DEFAULT NULL,
  PRIMARY KEY (`id_riwayat`),
  KEY `idx_riwayat_pesanan` (`id_pesanan`),
  CONSTRAINT `fk_riwayat_pesanan` FOREIGN KEY (`id_pesanan`) REFERENCES `pesanan` (`id_pesanan`) ON UPDATE CASCADE ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;

CREATE TABLE `pembayaran` (
  `id_pembayaran` INT NOT NULL AUTO_INCREMENT,
  `id_pesanan` INT NOT NULL,
  `id_admin` INT DEFAULT NULL,
  `metode_pembayaran` VARCHAR(50) NOT NULL,
  `status_pembayaran` VARCHAR(30) NOT NULL DEFAULT 'menunggu',
  `batas_waktu_bayar` DATETIME DEFAULT NULL,
  `tanggal_bayar` DATETIME DEFAULT NULL,
  `bukti_bayar` VARCHAR(255) DEFAULT NULL,
  `total_bayar` DECIMAL(12,2) NOT NULL DEFAULT 0.00,
  `ongkir` DECIMAL(12,2) NOT NULL DEFAULT 0.00,
  `potongan_promo` DECIMAL(12,2) NOT NULL DEFAULT 0.00,
  `biaya_aksesoris` DECIMAL(12,2) NOT NULL DEFAULT 0.00,
  `biaya_pembungkus` DECIMAL(12,2) NOT NULL DEFAULT 0.00,
  `subtotal_produk` DECIMAL(12,2) NOT NULL DEFAULT 0.00,
  PRIMARY KEY (`id_pembayaran`),
  UNIQUE KEY `uq_pembayaran_pesanan` (`id_pesanan`),
  KEY `idx_pembayaran_admin` (`id_admin`),
  CONSTRAINT `fk_pembayaran_pesanan` FOREIGN KEY (`id_pesanan`) REFERENCES `pesanan` (`id_pesanan`) ON UPDATE CASCADE ON DELETE CASCADE,
  CONSTRAINT `fk_pembayaran_admin` FOREIGN KEY (`id_admin`) REFERENCES `admin` (`id_admin`) ON UPDATE CASCADE ON DELETE SET NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;

CREATE TABLE `meminta_warna` (
  `id_chat` INT NOT NULL,
  `id_warna` INT NOT NULL,
  PRIMARY KEY (`id_chat`, `id_warna`),
  KEY `idx_meminta_warna_warna` (`id_warna`),
  CONSTRAINT `fk_meminta_warna_chat` FOREIGN KEY (`id_chat`) REFERENCES `pengajuan_chat` (`id_chat`) ON UPDATE CASCADE ON DELETE CASCADE,
  CONSTRAINT `fk_meminta_warna_warna` FOREIGN KEY (`id_warna`) REFERENCES `warna_pembungkus` (`id_warna`) ON UPDATE CASCADE ON DELETE RESTRICT
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;

CREATE TABLE `meminta_bunga` (
  `id_chat` INT NOT NULL,
  `id_bunga` INT NOT NULL,
  `jumlah_diminta` INT NOT NULL DEFAULT 1,
  PRIMARY KEY (`id_chat`, `id_bunga`),
  KEY `idx_meminta_bunga_bunga` (`id_bunga`),
  CONSTRAINT `fk_meminta_bunga_chat` FOREIGN KEY (`id_chat`) REFERENCES `pengajuan_chat` (`id_chat`) ON UPDATE CASCADE ON DELETE CASCADE,
  CONSTRAINT `fk_meminta_bunga_bunga` FOREIGN KEY (`id_bunga`) REFERENCES `bunga` (`id_bunga`) ON UPDATE CASCADE ON DELETE RESTRICT
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;

CREATE TABLE `memesan` (
  `id_pesanan` INT NOT NULL,
  `id_buket` INT NOT NULL,
  `jumlah_buket` INT NOT NULL DEFAULT 1,
  PRIMARY KEY (`id_pesanan`, `id_buket`),
  KEY `idx_memesan_buket` (`id_buket`),
  CONSTRAINT `fk_memesan_pesanan` FOREIGN KEY (`id_pesanan`) REFERENCES `pesanan` (`id_pesanan`) ON UPDATE CASCADE ON DELETE CASCADE,
  CONSTRAINT `fk_memesan_buket` FOREIGN KEY (`id_buket`) REFERENCES `buket_jadi` (`id_buket`) ON UPDATE CASCADE ON DELETE RESTRICT
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;

CREATE TABLE `diberi_aksesoris` (
  `id_pesanan` INT NOT NULL,
  `id_aksesoris` INT NOT NULL,
  `jumlah_aksesoris` INT NOT NULL DEFAULT 1,
  PRIMARY KEY (`id_pesanan`, `id_aksesoris`),
  KEY `idx_diberi_aksesoris_aksesoris` (`id_aksesoris`),
  CONSTRAINT `fk_diberi_aksesoris_pesanan` FOREIGN KEY (`id_pesanan`) REFERENCES `pesanan` (`id_pesanan`) ON UPDATE CASCADE ON DELETE CASCADE,
  CONSTRAINT `fk_diberi_aksesoris_aksesoris` FOREIGN KEY (`id_aksesoris`) REFERENCES `aksesoris` (`id_aksesoris`) ON UPDATE CASCADE ON DELETE RESTRICT
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;

CREATE TABLE `memilih_bunga` (
  `id_pesanan` INT NOT NULL,
  `id_bunga` INT NOT NULL,
  `jumlah_tangkai` INT NOT NULL DEFAULT 1,
  PRIMARY KEY (`id_pesanan`, `id_bunga`),
  KEY `idx_memilih_bunga_bunga` (`id_bunga`),
  CONSTRAINT `fk_memilih_bunga_pesanan` FOREIGN KEY (`id_pesanan`) REFERENCES `pesanan` (`id_pesanan`) ON UPDATE CASCADE ON DELETE CASCADE,
  CONSTRAINT `fk_memilih_bunga_bunga` FOREIGN KEY (`id_bunga`) REFERENCES `bunga` (`id_bunga`) ON UPDATE CASCADE ON DELETE RESTRICT
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;

-- ============================================================
-- DATA AWAL (SEED) UNTUK FITUR KATALOG & CUSTOM BOUQUET
-- ============================================================

INSERT INTO `bunga` (`id_admin`, `tipe_bunga`, `warna_bunga`, `harga_tangkai`, `stok`) VALUES
(NULL, 'Mawar', 'Pink', 12000.00, 40),
(NULL, 'Mawar', 'Merah', 12000.00, 35),
(NULL, 'Mawar', 'Putih', 12000.00, 30),
(NULL, 'Tulip', 'Pink', 18000.00, 25),
(NULL, 'Tulip', 'Putih', 18000.00, 20),
(NULL, 'Tulip', 'Biru', 18000.00, 0),
(NULL, 'Lily', 'Pink', 22000.00, 18),
(NULL, 'Lily', 'Putih', 22000.00, 22),
(NULL, 'Lily', 'Kuning', 22000.00, 12),
(NULL, 'Anyelir', 'Merah', 10000.00, 30),
(NULL, 'Anyelir', 'Putih', 10000.00, 28),
(NULL, 'Anyelir', 'Kuning', 10000.00, 24),
(NULL, 'Sunflower', 'Kuning', 15000.00, 20);

INSERT INTO `pembungkus` (`id_admin`, `jenis_pembungkus`, `harga`, `stok`) VALUES
(NULL, 'Kertas Korea Premium', 15000.00, 50),
(NULL, 'Kertas Cellophane', 8000.00, 60),
(NULL, 'Kertas Kraft Natural', 10000.00, 40),
(NULL, 'Box Mawar Elegan', 25000.00, 15);

INSERT INTO `warna_pembungkus` (`nama_warna`, `kode_warna`, `harga_tambahan`) VALUES
('Soft Pink', '#F8BBD0', 0.00),
('Putih', '#FFFFFF', 0.00),
('Krem', '#F5E6D3', 0.00),
('Lavender', '#D1C4E9', 0.00),
('Merah Muda', '#F48FB1', 0.00);

INSERT INTO `aksesoris` (`id_admin`, `nama_aksesoris`, `kategori`, `harga`, `stok`) VALUES
(NULL, 'Kartu Ucapan Floral', 'Kartu Ucapan', 5000.00, 100),
(NULL, 'Kartu Ucapan Premium', 'Kartu Ucapan', 10000.00, 50),
(NULL, 'Pita Satin', 'Pita', 3000.00, 80),
(NULL, 'Boneka Mini Bear', 'Mainan', 20000.00, 10),
(NULL, 'Lampu Fairy', 'Dekorasi', 12000.00, 25);

INSERT INTO `buket_jadi` (`id_admin`, `nama_buket`, `deskripsi`, `harga`, `stok`) VALUES
(NULL, 'Pink Rose Romance', '5 tangkai mawar pink, baby breath, daun eucalyptus, wrapping kertas pastel dan pita satin.', 185000.00, 12),
(NULL, 'Blush Tulip Garden', '7 tangkai tulip pink, baby breath, wrapping kertas korea krem dan pita satin.', 215000.00, 8),
(NULL, 'Soft Lily Serenity', '5 tangkai lily pink, baby breath, daun hijau, wrapping kertas korea krem-pink.', 235000.00, 6),
(NULL, 'Lily & Rose Harmony', '4 tangkai lily putih, 4 tangkai mawar pink, baby breath, wrapping kertas pastel.', 260000.00, 5),
(NULL, 'Red Rose Elegance', '9 tangkai mawar merah, baby breath, wrapping kertas hitam elegan dan pita satin.', 195000.00, 10),
(NULL, 'Sunflower Sunshine', '5 tangkai bunga matahari, baby breath, wrapping kertas kraft natural.', 175000.00, 9),
(NULL, 'Lavender Dream', 'Lavender segar dengan baby breath dan wrapping kertas ungu lembut.', 210000.00, 0),
(NULL, 'Tulip Mix Pastel', 'Campuran tulip pink dan putih, baby breath, wrapping kertas korea pastel.', 225000.00, 7),
(NULL, 'Mix Bloom Signature', 'Perpaduan mawar, lily, dan anyelir pilihan dengan wrapping kertas premium.', 245000.00, 6),
(NULL, 'Mix Bloom Deluxe', 'Buket campuran bunga musiman dengan wrapping kertas premium dan pita satin.', 285000.00, 4);

INSERT INTO `promo` (`kode_promo`, `nama_promo`, `jenis_diskon`, `nilai_diskon`, `min_pembelian`, `maks_diskon`, `kuota`, `tanggal_mulai`, `tanggal_selesai`, `status_promo`) VALUES
('BLOOM15', 'Promo Musim Bunga', 'persen', 15.00, 100000.00, 50000.00, 25, NOW(), DATE_ADD(NOW(), INTERVAL 3 DAY), 'aktif');
