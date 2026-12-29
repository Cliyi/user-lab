-- 实验一建库建表脚本（首次执行；密码请改成你自己的实验密码，并与 $env:DB_PASSWORD 一致）
CREATE DATABASE IF NOT EXISTS user_lab CHARACTER SET utf8mb4;
CREATE USER IF NOT EXISTS 'labuser'@'localhost' IDENTIFIED BY 'change_this_password';
GRANT ALL PRIVILEGES ON user_lab.* TO 'labuser'@'localhost';
USE user_lab;
CREATE TABLE users (
  id BIGINT PRIMARY KEY AUTO_INCREMENT,
  name VARCHAR(50) NOT NULL,
  email VARCHAR(100) NOT NULL
);
