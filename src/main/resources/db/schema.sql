-- Employee Management System Database Schema
-- PostgreSQL 14

-- Create database (run this separately as superuser)
-- CREATE DATABASE employee_db;
-- CREATE USER employee_user WITH PASSWORD 'employee_pass';
-- GRANT ALL PRIVILEGES ON DATABASE employee_db TO employee_user;

-- Connect to employee_db and run the following:

-- Drop table if exists (for clean setup)
DROP TABLE IF EXISTS employees CASCADE;

-- Create employees table
CREATE TABLE employees (
    id BIGSERIAL PRIMARY KEY,
    first_name VARCHAR(50) NOT NULL,
    last_name VARCHAR(50) NOT NULL,
    email VARCHAR(100) NOT NULL UNIQUE,
    department VARCHAR(50) NOT NULL,
    salary DECIMAL(10, 2) NOT NULL CHECK (salary > 0),
    hire_date DATE NOT NULL,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP
);

-- Create indexes for better query performance
CREATE INDEX idx_employees_department ON employees(department);
CREATE INDEX idx_employees_email ON employees(email);
CREATE INDEX idx_employees_hire_date ON employees(hire_date);

-- Grant permissions to application user
GRANT ALL PRIVILEGES ON TABLE employees TO employee_user;
GRANT USAGE, SELECT ON SEQUENCE employees_id_seq TO employee_user;

-- No sample data - employees will be added through the UI
