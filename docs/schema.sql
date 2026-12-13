-- Schema MySQL tham khảo; Hibernate tạo/cập nhật bảng khi khởi động.
CREATE DATABASE IF NOT EXISTS haanh_hr CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
USE haanh_hr;
CREATE TABLE IF NOT EXISTS departments(id BIGINT AUTO_INCREMENT PRIMARY KEY,name VARCHAR(80) NOT NULL UNIQUE);
CREATE TABLE IF NOT EXISTS positions(id BIGINT AUTO_INCREMENT PRIMARY KEY,name VARCHAR(80) NOT NULL UNIQUE);
CREATE TABLE IF NOT EXISTS employees(
 id BIGINT AUTO_INCREMENT PRIMARY KEY, full_name VARCHAR(100) NOT NULL,
 email VARCHAR(120) NOT NULL,phone VARCHAR(20),address VARCHAR(255),
 department_id BIGINT NOT NULL,position_id BIGINT NOT NULL,
 salary DECIMAL(15,2) NOT NULL,join_date DATE NOT NULL,active BOOLEAN NOT NULL DEFAULT TRUE,
 FOREIGN KEY(department_id) REFERENCES departments(id),FOREIGN KEY(position_id) REFERENCES positions(id)
);
CREATE TABLE IF NOT EXISTS users(
 employee_id BIGINT PRIMARY KEY,username VARCHAR(30) NOT NULL UNIQUE,
 password VARCHAR(255) NOT NULL,role VARCHAR(20) NOT NULL,
 FOREIGN KEY(employee_id) REFERENCES employees(id)
);
CREATE TABLE IF NOT EXISTS leave_requests(
 id BIGINT AUTO_INCREMENT PRIMARY KEY,employee_id BIGINT NOT NULL,
 start_date DATE NOT NULL,end_date DATE NOT NULL,reason VARCHAR(500) NOT NULL,
 status VARCHAR(255) NOT NULL,version BIGINT,
 FOREIGN KEY(employee_id) REFERENCES employees(id)
);
CREATE TABLE IF NOT EXISTS payrolls(
 id BIGINT AUTO_INCREMENT PRIMARY KEY,employee_id BIGINT NOT NULL,
 pay_month INT NOT NULL,pay_year INT NOT NULL,days DECIMAL(5,2) NOT NULL,
 base_salary DECIMAL(18,2) NOT NULL,bonus DECIMAL(18,2) NOT NULL,
 penalty DECIMAL(18,2) NOT NULL,net DECIMAL(18,2) NOT NULL,
 UNIQUE(employee_id,pay_month,pay_year),FOREIGN KEY(employee_id) REFERENCES employees(id)
);
-- Tài khoản mẫu được tạo bằng DemoData với mật khẩu BCrypt.
