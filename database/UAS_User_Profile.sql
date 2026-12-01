-- MIGRASI FITUR USER PROFILE - SIKURSUS DESKTOP
-- Jalankan pada database db_sikursus melalui HeidiSQL/phpMyAdmin.
-- Script ini aman dijalankan berulang kali pada MySQL/MariaDB.

CREATE DATABASE IF NOT EXISTS db_sikursus
  CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
USE db_sikursus;

DELIMITER //

DROP PROCEDURE IF EXISTS tambah_kolom_user_profile//
CREATE PROCEDURE tambah_kolom_user_profile()
BEGIN
    IF NOT EXISTS (
        SELECT 1 FROM INFORMATION_SCHEMA.COLUMNS
        WHERE TABLE_SCHEMA = DATABASE()
          AND TABLE_NAME = 'users'
          AND COLUMN_NAME = 'nama_lengkap'
    ) THEN
        ALTER TABLE users ADD COLUMN nama_lengkap VARCHAR(120) NULL AFTER username;
    END IF;

    IF NOT EXISTS (
        SELECT 1 FROM INFORMATION_SCHEMA.COLUMNS
        WHERE TABLE_SCHEMA = DATABASE()
          AND TABLE_NAME = 'users'
          AND COLUMN_NAME = 'email'
    ) THEN
        ALTER TABLE users ADD COLUMN email VARCHAR(150) NULL AFTER nama_lengkap;
    END IF;

    IF NOT EXISTS (
        SELECT 1 FROM INFORMATION_SCHEMA.COLUMNS
        WHERE TABLE_SCHEMA = DATABASE()
          AND TABLE_NAME = 'users'
          AND COLUMN_NAME = 'no_hp'
    ) THEN
        ALTER TABLE users ADD COLUMN no_hp VARCHAR(25) NULL AFTER email;
    END IF;

    IF NOT EXISTS (
        SELECT 1 FROM INFORMATION_SCHEMA.COLUMNS
        WHERE TABLE_SCHEMA = DATABASE()
          AND TABLE_NAME = 'users'
          AND COLUMN_NAME = 'foto_profil'
    ) THEN
        ALTER TABLE users ADD COLUMN foto_profil LONGBLOB NULL AFTER no_hp;
    END IF;
END//

CALL tambah_kolom_user_profile()//
DROP PROCEDURE tambah_kolom_user_profile//

UPDATE users
SET nama_lengkap = username
WHERE nama_lengkap IS NULL OR TRIM(nama_lengkap) = ''//

DELIMITER ;
