-- PHARMACARE (JV-HC-003) MySQL 8 Database Export

CREATE DATABASE IF NOT EXISTS pharmacare;
USE pharmacare;

SET FOREIGN_KEY_CHECKS = 0;
DROP TABLE IF EXISTS expiry_alerts, stock_transactions, purchase_items, purchases, sale_items, sales, prescriptions, products, customers, suppliers, categories, users;
SET FOREIGN_KEY_CHECKS = 1;

CREATE TABLE users (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    email VARCHAR(120) NOT NULL UNIQUE,
    password VARCHAR(255) NOT NULL,
    name VARCHAR(100) NOT NULL,
    role VARCHAR(30) NOT NULL DEFAULT 'CUSTOMER',
    phone VARCHAR(25),
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP
);

CREATE TABLE categories (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    name VARCHAR(100) NOT NULL UNIQUE,
    description VARCHAR(500),
    is_active BOOLEAN NOT NULL DEFAULT TRUE
);

CREATE TABLE suppliers (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    name VARCHAR(150) NOT NULL,
    contact_person VARCHAR(100),
    phone VARCHAR(30),
    email VARCHAR(120),
    address VARCHAR(300),
    is_active BOOLEAN NOT NULL DEFAULT TRUE
);

CREATE TABLE products (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    name VARCHAR(150) NOT NULL,
    category_id BIGINT,
    supplier_id BIGINT,
    generic_name VARCHAR(150),
    batch_number VARCHAR(60) NOT NULL,
    expiry_date DATE NOT NULL,
    quantity INT NOT NULL DEFAULT 0,
    unit_price DECIMAL(10,2) NOT NULL DEFAULT 0.00,
    selling_price DECIMAL(10,2) NOT NULL DEFAULT 0.00,
    reorder_level INT NOT NULL DEFAULT 10,
    is_active BOOLEAN NOT NULL DEFAULT TRUE,
    description VARCHAR(600),
    CONSTRAINT fk_prod_category FOREIGN KEY (category_id) REFERENCES categories(id),
    CONSTRAINT fk_prod_supplier FOREIGN KEY (supplier_id) REFERENCES suppliers(id)
);

CREATE TABLE customers (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    user_id BIGINT,
    first_name VARCHAR(80) NOT NULL,
    last_name VARCHAR(80) NOT NULL,
    phone VARCHAR(30),
    email VARCHAR(120),
    address VARCHAR(300),
    loyalty_points INT NOT NULL DEFAULT 0,
    CONSTRAINT fk_cust_user FOREIGN KEY (user_id) REFERENCES users(id)
);

CREATE TABLE prescriptions (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    patient_name VARCHAR(120) NOT NULL,
    patient_age INT,
    gender VARCHAR(20),
    doctor_name VARCHAR(120) NOT NULL,
    prescription_date DATE NOT NULL,
    medications TEXT NOT NULL,
    instructions TEXT,
    status VARCHAR(30) NOT NULL DEFAULT 'PENDING',
    patient_id BIGINT,
    is_active BOOLEAN NOT NULL DEFAULT TRUE,
    CONSTRAINT fk_rx_patient FOREIGN KEY (patient_id) REFERENCES customers(id)
);

CREATE TABLE sales (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    user_id BIGINT,
    customer_name VARCHAR(120) NOT NULL,
    sale_date TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    total_amount DECIMAL(12,2) NOT NULL DEFAULT 0.00,
    discount DECIMAL(12,2) NOT NULL DEFAULT 0.00,
    tax DECIMAL(12,2) NOT NULL DEFAULT 0.00,
    grand_total DECIMAL(12,2) NOT NULL DEFAULT 0.00,
    payment_method VARCHAR(40) NOT NULL DEFAULT 'CASH',
    invoice_number VARCHAR(50) NOT NULL UNIQUE,
    status VARCHAR(30) NOT NULL DEFAULT 'COMPLETED',
    CONSTRAINT fk_sale_user FOREIGN KEY (user_id) REFERENCES users(id)
);

CREATE TABLE sale_items (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    sale_id BIGINT NOT NULL,
    product_id BIGINT NOT NULL,
    quantity INT NOT NULL,
    unit_price DECIMAL(10,2) NOT NULL,
    total_price DECIMAL(12,2) NOT NULL,
    batch_number VARCHAR(60),
    expiry_date DATE,
    CONSTRAINT fk_sale_item_sale FOREIGN KEY (sale_id) REFERENCES sales(id),
    CONSTRAINT fk_sale_item_prod FOREIGN KEY (product_id) REFERENCES products(id)
);

CREATE TABLE purchases (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    supplier_id BIGINT NOT NULL,
    purchase_date DATE NOT NULL,
    total_amount DECIMAL(12,2) NOT NULL DEFAULT 0.00,
    invoice_number VARCHAR(60) NOT NULL UNIQUE,
    status VARCHAR(30) NOT NULL DEFAULT 'RECEIVED',
    notes VARCHAR(500),
    CONSTRAINT fk_purchase_supplier FOREIGN KEY (supplier_id) REFERENCES suppliers(id)
);

CREATE TABLE purchase_items (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    purchase_id BIGINT NOT NULL,
    product_id BIGINT NOT NULL,
    quantity INT NOT NULL,
    unit_price DECIMAL(10,2) NOT NULL,
    total_price DECIMAL(12,2) NOT NULL,
    batch_number VARCHAR(60),
    expiry_date DATE,
    CONSTRAINT fk_po_item_po FOREIGN KEY (purchase_id) REFERENCES purchases(id),
    CONSTRAINT fk_po_item_prod FOREIGN KEY (product_id) REFERENCES products(id)
);

CREATE TABLE stock_transactions (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    product_id BIGINT NOT NULL,
    transaction_type VARCHAR(30) NOT NULL,
    quantity INT NOT NULL,
    reference_id VARCHAR(80),
    transaction_date TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    notes VARCHAR(400),
    CONSTRAINT fk_tx_product FOREIGN KEY (product_id) REFERENCES products(id)
);

CREATE TABLE expiry_alerts (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    product_id BIGINT NOT NULL,
    alert_date DATE NOT NULL,
    alert_type VARCHAR(30) NOT NULL,
    is_active BOOLEAN NOT NULL DEFAULT TRUE,
    sent_at TIMESTAMP NULL,
    CONSTRAINT fk_alert_product FOREIGN KEY (product_id) REFERENCES products(id)
);

INSERT INTO users (email, password, name, role, phone) VALUES
('admin@pharmacare.com', '$2a$10$N9qo8uLOickgx2ZMRZoMyeIjZAgcfl7p92ldGxad68LJZdL17lhWy', 'System Admin', 'ADMIN', '+91-9876543210'),
('pharmacist@pharmacare.com', '$2a$10$N9qo8uLOickgx2ZMRZoMyeIjZAgcfl7p92ldGxad68LJZdL17lhWy', 'Dr. Ananya Deshmukh', 'PHARMACIST', '+91-9876543211'),
('customer@pharmacare.com', '$2a$10$N9qo8uLOickgx2ZMRZoMyeIjZAgcfl7p92ldGxad68LJZdL17lhWy', 'Rohan Kulkarni', 'CUSTOMER', '+91-9876543212');

INSERT INTO categories (name, description, is_active) VALUES
('Antibiotics', 'Prescription antibacterial medications', TRUE),
('Analgesics', 'Pain relief and antipyretic formulations', TRUE),
('Cardiovascular', 'Blood pressure and cardiac care medicines', TRUE),
('Diabetes Care', 'Oral hypoglycemics and insulin supplies', TRUE),
('Vitamins & Supplements', 'OTC nutritional and immunity supplements', TRUE);

INSERT INTO suppliers (name, contact_person, phone, email, address, is_active) VALUES
('MedCore Distributors Ltd.', 'Rajesh Sharma', '+91-22-4001-1200', 'orders@medcore.example.com', 'Andheri East, Mumbai, MH', TRUE),
('Apex Pharma Logistics', 'Priya Nair', '+91-20-6612-8800', 'supply@apexpharma.example.com', 'Hinjewadi Phase 2, Pune, MH', TRUE),
('GlobalHealth Wholesale', 'Vikram Mehta', '+91-712-224-5500', 'sales@globalhealth.example.com', 'Sitabuldi, Nagpur, MH', TRUE);

INSERT INTO products (name, category_id, supplier_id, generic_name, batch_number, expiry_date, quantity, unit_price, selling_price, reorder_level, is_active, description) VALUES
('Amoxil 500mg', 1, 1, 'Amoxicillin', 'AMX-2026-01', DATE_ADD(CURDATE(), INTERVAL 180 DAY), 120, 4.50, 7.50, 20, TRUE, 'Broad-spectrum penicillin antibiotic capsules'),
('Paracip 650mg', 2, 2, 'Paracetamol', 'PRC-2026-09', DATE_ADD(CURDATE(), INTERVAL 240 DAY), 8, 1.20, 2.50, 15, TRUE, 'Fever and mild pain relief tablets (Low Stock)'),
('AmloPress 5mg', 3, 1, 'Amlodipine', 'AML-2026-04', DATE_ADD(CURDATE(), INTERVAL 22 DAY), 45, 3.00, 5.25, 10, TRUE, 'Calcium channel blocker (30-day expiry notice)'),
('GlucoMet 500mg', 4, 3, 'Metformin HCl', 'GLM-2026-02', DATE_ADD(CURDATE(), INTERVAL 12 DAY), 30, 2.80, 4.90, 10, TRUE, 'First-line oral therapy for Type 2 diabetes (15-day warning)'),
('AzithroCare 250mg', 1, 2, 'Azithromycin', 'AZC-2026-11', DATE_ADD(CURDATE(), INTERVAL 5 DAY), 18, 5.00, 8.75, 10, TRUE, 'Macrolide antibiotic pack (7-day critical alert)'),
('CoughEase Syrup', 2, 3, 'Dextromethorphan', 'CES-2025-12', DATE_SUB(CURDATE(), INTERVAL 10 DAY), 12, 3.50, 6.00, 10, TRUE, 'Expired batch flagged for quarantine write-off');

INSERT INTO customers (user_id, first_name, last_name, phone, email, address, loyalty_points) VALUES
(3, 'Rohan', 'Kulkarni', '+91-9876543212', 'customer@pharmacare.com', 'Civil Lines, Akola, MH', 120),
(NULL, 'Meera', 'Joshi', '+91-9822001122', 'meera.joshi@example.com', 'Jatharpeth, Akola, MH', 65);

INSERT INTO prescriptions (patient_name, patient_age, gender, doctor_name, prescription_date, medications, instructions, status, patient_id, is_active) VALUES
('Rohan Kulkarni', 34, 'Male', 'Dr. S. Deshpande', CURDATE(), 'Amoxil 500mg - 1 capsule every 8 hours for 5 days', 'Complete full course after meals', 'PENDING', 1, TRUE),
('Meera Joshi', 58, 'Female', 'Dr. K. Patil', DATE_SUB(CURDATE(), INTERVAL 2 DAY), 'AmloPress 5mg - 1 tablet daily; GlucoMet 500mg - twice daily', 'Monitor blood pressure weekly', 'FILLED', 2, TRUE);

INSERT INTO purchases (supplier_id, purchase_date, total_amount, invoice_number, status, notes) VALUES
(1, DATE_SUB(CURDATE(), INTERVAL 5 DAY), 540.00, 'PO-20261209-001', 'RECEIVED', 'Monthly antibiotic restock');

INSERT INTO purchase_items (purchase_id, product_id, quantity, unit_price, total_price, batch_number, expiry_date) VALUES
(1, 1, 120, 4.50, 540.00, 'AMX-2026-01', DATE_ADD(CURDATE(), INTERVAL 180 DAY));

INSERT INTO sales (user_id, customer_name, sale_date, total_amount, discount, tax, grand_total, payment_method, invoice_number, status) VALUES
(2, 'Rohan Kulkarni', NOW(), 22.50, 0.00, 2.25, 24.75, 'UPI', 'INV-20261214-SAMPLE', 'COMPLETED');

INSERT INTO sale_items (sale_id, product_id, quantity, unit_price, total_price, batch_number, expiry_date) VALUES
(1, 1, 3, 7.50, 22.50, 'AMX-2026-01', DATE_ADD(CURDATE(), INTERVAL 180 DAY));

INSERT INTO stock_transactions (product_id, transaction_type, quantity, reference_id, notes) VALUES
(1, 'PURCHASE_IN', 120, 'PO-20261209-001', 'Initial batch receipt from MedCore'),
(1, 'SALE_OUT', 3, 'INV-20261214-SAMPLE', 'POS sale to Rohan Kulkarni');

INSERT INTO expiry_alerts (product_id, alert_date, alert_type, is_active, sent_at) VALUES
(3, CURDATE(), 'NOTICE_30_DAYS', TRUE, NOW()),
(4, CURDATE(), 'WARNING_15_DAYS', TRUE, NOW()),
(5, CURDATE(), 'CRITICAL_7_DAYS', TRUE, NOW()),
(6, CURDATE(), 'EXPIRED', TRUE, NOW());