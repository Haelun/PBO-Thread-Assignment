-- ============================================================
-- Script inisialisasi database untuk proyek Java Thread & DB
-- Jalankan sekali di MySQL sebelum menjalankan aplikasi Java.
-- ============================================================

CREATE DATABASE IF NOT EXISTS java_thread_db
    CHARACTER SET utf8mb4
    COLLATE utf8mb4_unicode_ci;

USE java_thread_db;

CREATE TABLE IF NOT EXISTS students (
    id    INT          NOT NULL AUTO_INCREMENT PRIMARY KEY,
    nim   VARCHAR(20)  NOT NULL UNIQUE,
    name  VARCHAR(100) NOT NULL,
    major VARCHAR(100) NOT NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- Data contoh
INSERT IGNORE INTO students (nim, name, major) VALUES
    ('2024001', 'Andi Pratama',   'Teknik Informatika'),
    ('2024002', 'Budi Santoso',   'Sistem Informasi'),
    ('2024003', 'Citra Dewi',     'Ilmu Komputer');
