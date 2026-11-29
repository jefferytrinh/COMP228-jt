CREATE DATABASE campus_atm_db;

USE campus_atm_db;

CREATE TABLE accounts
(
    account_id INT AUTO_INCREMENT PRIMARY KEY,
    account_number VARCHAR(20) UNIQUE NOT NULL,
    customer_name VARCHAR(100) NOT NULL,
    pin_hash VARCHAR(50) NOT NULL,
    balance DECIMAL(12,2) NOT NULL
);

CREATE TABLE transactions
(
    transaction_id BIGINT AUTO_INCREMENT PRIMARY KEY,
    account_id INT NOT NULL,
    transaction_type VARCHAR(20) NOT NULL,
    amount DECIMAL(12,2) NOT NULL,
    balance_after DECIMAL(12,2) NOT NULL,
    transaction_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP,

    FOREIGN KEY(account_id)
    REFERENCES accounts(account_id)
);

INSERT INTO accounts
(account_number, customer_name, pin_hash, balance)
VALUES
('111111', 'John Smith', '1234', 1000.00);

INSERT INTO accounts
(account_number, customer_name, pin_hash, balance)
VALUES
('222222', 'Sarah Jones', '4321', 500.00);