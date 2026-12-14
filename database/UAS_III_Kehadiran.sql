-- UAS III PBO: Modul Kehadiran SIKURSUS Desktop
-- Jalankan satu kali pada database db_sikursus melalui HeidiSQL/phpMyAdmin.

CREATE DATABASE IF NOT EXISTS db_sikursus
    CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
USE db_sikursus;

CREATE TABLE IF NOT EXISTS kehadiran (
    id_kehadiran INT NOT NULL AUTO_INCREMENT,
    id_pendaftaran INT NOT NULL,
    pertemuan INT NOT NULL,
    tanggal DATE NOT NULL,
    status ENUM('Hadir', 'Izin', 'Sakit', 'Alpa') NOT NULL DEFAULT 'Hadir',
    keterangan VARCHAR(255) NULL,
    PRIMARY KEY (id_kehadiran),
    UNIQUE KEY uk_kehadiran_pendaftaran_pertemuan (id_pendaftaran, pertemuan),
    KEY idx_kehadiran_tanggal (tanggal),
    CONSTRAINT fk_kehadiran_pendaftaran
        FOREIGN KEY (id_pendaftaran)
        REFERENCES pendaftaran (id_pendaftaran)
        ON UPDATE CASCADE
        ON DELETE CASCADE,
    CONSTRAINT chk_kehadiran_pertemuan CHECK (pertemuan BETWEEN 1 AND 100)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;
