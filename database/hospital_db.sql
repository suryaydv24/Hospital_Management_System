DROP DATABASE IF EXISTS hospital_db;
CREATE DATABASE hospital_db CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
USE hospital_db;

SET FOREIGN_KEY_CHECKS = 0;
DROP TABLE IF EXISTS bills;
DROP TABLE IF EXISTS appointments;
DROP TABLE IF EXISTS patients;
DROP TABLE IF EXISTS doctors;
DROP TABLE IF EXISTS departments;
DROP TABLE IF EXISTS users;
SET FOREIGN_KEY_CHECKS = 1;

CREATE TABLE users (
    id INT AUTO_INCREMENT PRIMARY KEY,
    name VARCHAR(120) NOT NULL,
    email VARCHAR(160) NOT NULL UNIQUE,
    password_hash VARCHAR(100) NOT NULL,
    role ENUM('ADMIN','STAFF','USER') NOT NULL,
    phone VARCHAR(30) NOT NULL,
    address VARCHAR(255),
    active BOOLEAN NOT NULL DEFAULT TRUE,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP
);

CREATE TABLE departments (
    id INT AUTO_INCREMENT PRIMARY KEY,
    name VARCHAR(100) NOT NULL UNIQUE,
    description VARCHAR(500)
);

CREATE TABLE doctors (
    id INT AUTO_INCREMENT PRIMARY KEY,
    department_id INT NOT NULL,
    name VARCHAR(120) NOT NULL,
    specialization VARCHAR(120) NOT NULL,
    email VARCHAR(160) NOT NULL UNIQUE,
    phone VARCHAR(30) NOT NULL,
    active BOOLEAN NOT NULL DEFAULT TRUE,
    CONSTRAINT fk_doctor_department FOREIGN KEY (department_id) REFERENCES departments(id) ON DELETE RESTRICT
);

CREATE TABLE patients (
    id INT AUTO_INCREMENT PRIMARY KEY,
    user_id INT NULL,
    name VARCHAR(120) NOT NULL,
    gender VARCHAR(20) NOT NULL,
    dob DATE,
    blood_group VARCHAR(10),
    phone VARCHAR(30) NOT NULL,
    email VARCHAR(160) NOT NULL,
    address VARCHAR(255),
    medical_history TEXT,
    CONSTRAINT fk_patient_user FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE SET NULL
);

CREATE TABLE appointments (
    id INT AUTO_INCREMENT PRIMARY KEY,
    patient_id INT NOT NULL,
    doctor_id INT NOT NULL,
    appointment_time DATETIME NOT NULL,
    reason VARCHAR(500) NOT NULL,
    status ENUM('PENDING','APPROVED','COMPLETED','CANCELLED') NOT NULL DEFAULT 'PENDING',
    notes VARCHAR(500),
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_appointment_patient FOREIGN KEY (patient_id) REFERENCES patients(id) ON DELETE CASCADE,
    CONSTRAINT fk_appointment_doctor FOREIGN KEY (doctor_id) REFERENCES doctors(id) ON DELETE RESTRICT
);

CREATE TABLE bills (
    id INT AUTO_INCREMENT PRIMARY KEY,
    patient_id INT NOT NULL,
    description VARCHAR(500) NOT NULL,
    amount DECIMAL(10,2) NOT NULL,
    status ENUM('UNPAID','PAID') NOT NULL DEFAULT 'UNPAID',
    payment_method VARCHAR(40),
    payment_reference VARCHAR(100),
    paid_at TIMESTAMP NULL,
    bill_date DATE NOT NULL,
    CONSTRAINT fk_bill_patient FOREIGN KEY (patient_id) REFERENCES patients(id) ON DELETE CASCADE
);

-- Seed account password for all three users: password123
-- New/changed passwords are stored as BCrypt hashes by the Java application.
INSERT INTO users(name,email,password_hash,role,phone,address,active) VALUES
('System Admin','admin@hms.com','{plain}password123','ADMIN','9800000001','Main Office',TRUE),
('Front Desk Staff','staff@hms.com','{plain}password123','STAFF','9800000002','Reception',TRUE),
('Patient User','user@hms.com','{plain}password123','USER','9800000003','Kathmandu',TRUE);

INSERT INTO departments(name,description) VALUES
('Cardiology','Heart and vascular care'),
('Neurology','Brain and nervous system care'),
('General Medicine','Primary medical consultation');

INSERT INTO doctors(department_id,name,specialization,email,phone,active) VALUES
(1,'Dr. Anil Sharma','Cardiologist','anil.sharma@hms.com','9800000101',TRUE),
(2,'Dr. Maya Thapa','Neurologist','maya.thapa@hms.com','9800000102',TRUE),
(3,'Dr. Sita Rai','Physician','sita.rai@hms.com','9800000103',TRUE);

INSERT INTO patients(user_id,name,gender,dob,blood_group,phone,email,address,medical_history) VALUES
(3,'Patient User','Male','1995-04-15','O+','9800000003','user@hms.com','Kathmandu','No known allergies');

INSERT INTO appointments(patient_id,doctor_id,appointment_time,reason,status,notes) VALUES
(1,1,DATE_ADD(NOW(), INTERVAL 1 DAY),'Routine chest pain consultation','PENDING','Initial booking');

INSERT INTO bills(patient_id,description,amount,status,bill_date) VALUES
(1,'Registration and consultation fee',500.00,'UNPAID',CURDATE());
