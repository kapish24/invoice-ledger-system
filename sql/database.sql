-- Invoice & Ledger Management System - Database Schema
CREATE DATABASE IF NOT EXISTS invoice_ledger
  CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
USE invoice_ledger;

DROP TABLE IF EXISTS payment;
DROP TABLE IF EXISTS invoice_item;
DROP TABLE IF EXISTS invoice;
DROP TABLE IF EXISTS customer;

CREATE TABLE customer (
    customer_id INT AUTO_INCREMENT PRIMARY KEY,
    name        VARCHAR(150) NOT NULL,
    phone       VARCHAR(30),
    address     VARCHAR(255)
);

CREATE TABLE invoice (
    invoice_id     INT AUTO_INCREMENT PRIMARY KEY,
    invoice_number VARCHAR(30)  NOT NULL UNIQUE,
    customer_id    INT          NOT NULL,
    date           DATE         NOT NULL,
    total          DECIMAL(12,2) NOT NULL DEFAULT 0,
    CONSTRAINT fk_invoice_customer FOREIGN KEY (customer_id)
        REFERENCES customer(customer_id) ON DELETE CASCADE
);

CREATE TABLE invoice_item (
    item_id     INT AUTO_INCREMENT PRIMARY KEY,
    invoice_id  INT NOT NULL,
    item_name   VARCHAR(150) NOT NULL,
    quantity    INT NOT NULL,
    price       DECIMAL(12,2) NOT NULL,
    total       DECIMAL(12,2) NOT NULL,
    CONSTRAINT fk_item_invoice FOREIGN KEY (invoice_id)
        REFERENCES invoice(invoice_id) ON DELETE CASCADE
);

CREATE TABLE payment (
    payment_id  INT AUTO_INCREMENT PRIMARY KEY,
    customer_id INT NOT NULL,
    amount      DECIMAL(12,2) NOT NULL,
    date        DATE NOT NULL,
    CONSTRAINT fk_payment_customer FOREIGN KEY (customer_id)
        REFERENCES customer(customer_id) ON DELETE CASCADE
);

-- Sample data
INSERT INTO customer (name, phone, address) VALUES
 ('Acme Traders',    '9876543210', '12 MG Road, Delhi'),
 ('Bright Supplies', '9812345678', '45 Ring Road, Mumbai'),
 ('Sunrise Corp',    '9900112233', '7 Park Street, Kolkata');

INSERT INTO invoice (invoice_number, customer_id, date, total) VALUES
 ('INV-20260101-0001', 1, '2026-01-01', 1500.00),
 ('INV-20260115-0002', 2, '2026-01-15',  850.00);

INSERT INTO invoice_item (invoice_id, item_name, quantity, price, total) VALUES
 (1, 'Widget A', 10, 100.00, 1000.00),
 (1, 'Widget B',  5, 100.00,  500.00),
 (2, 'Gadget X',  1, 850.00,  850.00);

INSERT INTO payment (customer_id, amount, date) VALUES
 (1, 500.00, '2026-01-10'),
 (2, 850.00, '2026-01-20');
