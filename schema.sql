CREATE DATABASE IF NOT EXISTS hospital_db;
USE hospital_db;

CREATE TABLE IF NOT EXISTS patients (
    id          INT PRIMARY KEY,
    name        VARCHAR(100) NOT NULL,
    `condition` VARCHAR(100) NOT NULL
);

CREATE TABLE IF NOT EXISTS vitals (
    id          INT AUTO_INCREMENT PRIMARY KEY,
    patient_id  INT NOT NULL,
    temperature INT NOT NULL,
    heart_rate  INT NOT NULL,
    recorded_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (patient_id) REFERENCES patients(id)
);

CREATE TABLE IF NOT EXISTS lab_results (
    id          INT AUTO_INCREMENT PRIMARY KEY,
    patient_id  INT NOT NULL,
    test_name   VARCHAR(100) NOT NULL,
    outcome     VARCHAR(20)  NOT NULL,
    FOREIGN KEY (patient_id) REFERENCES patients(id)
);

CREATE TABLE IF NOT EXISTS doctor_notes (
    id          INT AUTO_INCREMENT PRIMARY KEY,
    patient_id  INT NOT NULL,
    doctor      VARCHAR(50)  NOT NULL,
    note        VARCHAR(255) NOT NULL,
    FOREIGN KEY (patient_id) REFERENCES patients(id)
);

CREATE TABLE IF NOT EXISTS medicine_stock (
    medicine VARCHAR(100) PRIMARY KEY,
    quantity INT NOT NULL,
    CHECK (quantity >= 0)          -- the DB also refuses negative stock
);

CREATE TABLE IF NOT EXISTS dispense_log (
    id          INT AUTO_INCREMENT PRIMARY KEY,
    patient_id  INT NOT NULL,
    medicine    VARCHAR(100) NOT NULL,
    quantity    INT NOT NULL,
    pharmacist  VARCHAR(50)  NOT NULL,
    FOREIGN KEY (patient_id) REFERENCES patients(id)
);