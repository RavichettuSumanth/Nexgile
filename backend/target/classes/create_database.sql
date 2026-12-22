-- Run once as a MySQL admin user (e.g. root). Creates the empty database.
CREATE DATABASE IF NOT EXISTS factoryiq_db CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;

-- Optional: a dedicated application user instead of root (change the password!).
-- CREATE USER IF NOT EXISTS 'factoryiq'@'localhost' IDENTIFIED BY 'ChangeMe#2026';
-- GRANT ALL PRIVILEGES ON factoryiq_db.* TO 'factoryiq'@'localhost';
-- FLUSH PRIVILEGES;
