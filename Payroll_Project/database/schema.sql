CREATE DATABASE IF NOT EXISTS cognizant_payroll;
USE cognizant_payroll;

CREATE TABLE IF NOT EXISTS employees (
    emp_id INT PRIMARY KEY,
    name VARCHAR(100) NOT NULL,
    role VARCHAR(100) NOT NULL,
    basic_salary DOUBLE NOT NULL,
    leave_balance INT DEFAULT 12
);
