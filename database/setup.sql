CREATE DATABASE IF NOT EXISTS autoxpress_db;

CREATE USER IF NOT EXISTS 'admin'@'localhost' IDENTIFIED BY 'TEMP123';
ALTER USER 'admin'@'localhost' IDENTIFIED BY 'TEMP123';
CREATE USER IF NOT EXISTS 'admin'@'127.0.0.1' IDENTIFIED BY 'TEMP123';
ALTER USER 'admin'@'127.0.0.1' IDENTIFIED BY 'TEMP123';
CREATE USER IF NOT EXISTS 'admin'@'::1' IDENTIFIED BY 'TEMP123';
ALTER USER 'admin'@'::1' IDENTIFIED BY 'TEMP123';

GRANT ALL PRIVILEGES ON autoxpress_db.* TO 'admin'@'localhost';
GRANT ALL PRIVILEGES ON autoxpress_db.* TO 'admin'@'127.0.0.1';
GRANT ALL PRIVILEGES ON autoxpress_db.* TO 'admin'@'::1';
FLUSH PRIVILEGES;

USE autoxpress_db;

CREATE TABLE IF NOT EXISTS employees (
    employee_id INT AUTO_INCREMENT PRIMARY KEY,
    first_name VARCHAR(100) NOT NULL,
    last_name VARCHAR(100) NOT NULL,
    phone VARCHAR(30),
    email VARCHAR(150),
    job_title VARCHAR(100),
    hire_date DATE,
    salary DECIMAL(12, 2)
);

CREATE TABLE IF NOT EXISTS users (
    user_id INT AUTO_INCREMENT PRIMARY KEY,
    employee_id INT NULL,
    username VARCHAR(100) NOT NULL UNIQUE,
    password_hash VARCHAR(255) NOT NULL,
    role VARCHAR(30) NOT NULL DEFAULT 'Salesperson',
    account_status VARCHAR(20) NOT NULL DEFAULT 'Active'
);

-- Migration for databases created by the earlier minimal setup script.
ALTER TABLE users ADD COLUMN IF NOT EXISTS employee_id INT NULL;
ALTER TABLE users ADD COLUMN IF NOT EXISTS role VARCHAR(30) NOT NULL DEFAULT 'Salesperson';

-- Soft-archive flags preserve business records instead of permanently deleting them.
ALTER TABLE products ADD COLUMN IF NOT EXISTS is_archived BOOLEAN NOT NULL DEFAULT FALSE;
ALTER TABLE customers ADD COLUMN IF NOT EXISTS is_archived BOOLEAN NOT NULL DEFAULT FALSE;
ALTER TABLE suppliers ADD COLUMN IF NOT EXISTS is_archived BOOLEAN NOT NULL DEFAULT FALSE;
ALTER TABLE sales ADD COLUMN IF NOT EXISTS recorded_by_user_id INT NULL;
ALTER TABLE sales ADD COLUMN IF NOT EXISTS amount_paid DECIMAL(12, 2) NOT NULL DEFAULT 0;
ALTER TABLE customers ADD COLUMN IF NOT EXISTS recorded_by_user_id INT NULL;

INSERT INTO users (username, password_hash, role, account_status)
VALUES ('admin', 'TEMP123', 'Admin', 'Active')
ON DUPLICATE KEY UPDATE
    password_hash = 'TEMP123',
    role = 'Admin',
    account_status = 'Active';
