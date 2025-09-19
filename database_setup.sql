-- SplitWise Database Setup Script
-- Run this script to create the database and tables

-- Create database
CREATE DATABASE IF NOT EXISTS splitwise;
USE splitwise;

-- Create users table
CREATE TABLE IF NOT EXISTS users (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    email VARCHAR(255) NOT NULL UNIQUE,
    name VARCHAR(255) NOT NULL,
    phone_number VARCHAR(20),
    default_currency VARCHAR(3) DEFAULT 'USD',
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    last_login TIMESTAMP NULL
);

-- Create groups table
CREATE TABLE IF NOT EXISTS groups (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    name VARCHAR(255) NOT NULL,
    description TEXT,
    default_currency VARCHAR(3) DEFAULT 'USD',
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

-- Create group_members junction table
CREATE TABLE IF NOT EXISTS group_members (
    group_id BIGINT NOT NULL,
    user_id BIGINT NOT NULL,
    PRIMARY KEY (group_id, user_id),
    FOREIGN KEY (group_id) REFERENCES groups(id) ON DELETE CASCADE,
    FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE
);

-- Create expenses table
CREATE TABLE IF NOT EXISTS expenses (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    description VARCHAR(500) NOT NULL,
    amount DECIMAL(10,2) NOT NULL,
    currency VARCHAR(3) NOT NULL,
    category ENUM('FOOD', 'TRANSPORT', 'ENTERTAINMENT', 'UTILITIES', 'SHOPPING', 'HEALTHCARE', 'TRAVEL', 'EDUCATION', 'RENT', 'OTHER') NOT NULL,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    bill_image_path VARCHAR(500),
    payer_id BIGINT NOT NULL,
    group_id BIGINT NOT NULL,
    FOREIGN KEY (payer_id) REFERENCES users(id) ON DELETE CASCADE,
    FOREIGN KEY (group_id) REFERENCES groups(id) ON DELETE CASCADE
);

-- Create expense_participants table
CREATE TABLE IF NOT EXISTS expense_participants (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    expense_id BIGINT NOT NULL,
    user_id BIGINT NOT NULL,
    share DECIMAL(10,2) NOT NULL,
    is_paid BOOLEAN DEFAULT FALSE,
    FOREIGN KEY (expense_id) REFERENCES expenses(id) ON DELETE CASCADE,
    FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE
);

-- Create balances table
CREATE TABLE IF NOT EXISTS balances (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    user_id BIGINT NOT NULL,
    group_id BIGINT NOT NULL,
    amount DECIMAL(10,2) NOT NULL,
    currency VARCHAR(3) NOT NULL,
    last_updated TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    is_settled BOOLEAN DEFAULT FALSE,
    FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE,
    FOREIGN KEY (group_id) REFERENCES groups(id) ON DELETE CASCADE
);

-- Insert sample data
INSERT INTO users (email, name, phone_number, default_currency) VALUES
('john@example.com', 'John Doe', '+1234567890', 'USD'),
('jane@example.com', 'Jane Smith', '+1234567891', 'USD'),
('bob@example.com', 'Bob Johnson', '+1234567892', 'USD'),
('alice@example.com', 'Alice Brown', '+1234567893', 'USD');

INSERT INTO groups (name, description, default_currency) VALUES
('Roommates', 'Apartment expenses and utilities', 'USD'),
('Trip to Europe', 'Vacation expenses for European trip', 'EUR'),
('Office Lunch', 'Team lunch expenses', 'USD');

-- Add users to groups
INSERT INTO group_members (group_id, user_id) VALUES
(1, 1), (1, 2), (1, 3), (1, 4),  -- All users in Roommates group
(2, 1), (2, 2), (2, 3),           -- John, Jane, Bob in Europe trip
(3, 1), (3, 2);                    -- John and Jane in Office Lunch

-- Insert sample expenses
INSERT INTO expenses (description, amount, currency, category, payer_id, group_id) VALUES
('Grocery shopping', 50.00, 'USD', 'FOOD', 1, 1),
('Electricity bill', 80.00, 'USD', 'UTILITIES', 2, 1),
('Uber ride to airport', 25.50, 'USD', 'TRANSPORT', 3, 1),
('Restaurant dinner', 75.00, 'EUR', 'FOOD', 1, 2),
('Hotel booking', 120.00, 'EUR', 'TRAVEL', 2, 2),
('Office lunch', 15.00, 'USD', 'FOOD', 1, 3);

-- Insert sample expense participants
INSERT INTO expense_participants (expense_id, user_id, share, is_paid) VALUES
(1, 1, 12.50, TRUE),   -- John paid for groceries, owes 12.50
(1, 2, 12.50, FALSE),  -- Jane owes 12.50
(1, 3, 12.50, FALSE),  -- Bob owes 12.50
(1, 4, 12.50, FALSE),  -- Alice owes 12.50
(2, 1, 20.00, FALSE),  -- John owes 20.00 for electricity
(2, 2, 20.00, TRUE),   -- Jane paid for electricity, owes 20.00
(2, 3, 20.00, FALSE),  -- Bob owes 20.00
(2, 4, 20.00, FALSE),  -- Alice owes 20.00
(3, 1, 8.50, FALSE),   -- John owes 8.50 for Uber
(3, 2, 8.50, FALSE),   -- Jane owes 8.50
(3, 3, 8.50, TRUE),    -- Bob paid for Uber, owes 8.50
(3, 4, 8.50, FALSE),   -- Alice owes 8.50
(4, 1, 25.00, TRUE),   -- John paid for dinner, owes 25.00
(4, 2, 25.00, FALSE),  -- Jane owes 25.00
(4, 3, 25.00, FALSE),  -- Bob owes 25.00
(5, 1, 40.00, FALSE),  -- John owes 40.00 for hotel
(5, 2, 40.00, TRUE),   -- Jane paid for hotel, owes 40.00
(5, 3, 40.00, FALSE),  -- Bob owes 40.00
(6, 1, 7.50, TRUE),    -- John paid for lunch, owes 7.50
(6, 2, 7.50, FALSE);    -- Jane owes 7.50

-- Create indexes for better performance
CREATE INDEX idx_expenses_group_id ON expenses(group_id);
CREATE INDEX idx_expenses_payer_id ON expenses(payer_id);
CREATE INDEX idx_expenses_created_at ON expenses(created_at);
CREATE INDEX idx_expenses_category ON expenses(category);
CREATE INDEX idx_balances_user_id ON balances(user_id);
CREATE INDEX idx_balances_group_id ON balances(group_id);
CREATE INDEX idx_expense_participants_expense_id ON expense_participants(expense_id);
CREATE INDEX idx_expense_participants_user_id ON expense_participants(user_id);

-- Create views for common queries
CREATE VIEW user_balances AS
SELECT 
    u.id as user_id,
    u.name as user_name,
    g.id as group_id,
    g.name as group_name,
    COALESCE(SUM(ep.share), 0) as total_owed,
    COALESCE(SUM(CASE WHEN e.payer_id = u.id THEN e.amount ELSE 0 END), 0) as total_paid,
    (COALESCE(SUM(CASE WHEN e.payer_id = u.id THEN e.amount ELSE 0 END), 0) - COALESCE(SUM(ep.share), 0)) as net_balance
FROM users u
LEFT JOIN expense_participants ep ON u.id = ep.user_id
LEFT JOIN expenses e ON ep.expense_id = e.id
LEFT JOIN groups g ON e.group_id = g.id
GROUP BY u.id, u.name, g.id, g.name;

CREATE VIEW expense_summary AS
SELECT 
    e.id,
    e.description,
    e.amount,
    e.currency,
    e.category,
    e.created_at,
    u.name as payer_name,
    g.name as group_name,
    COUNT(ep.id) as participant_count
FROM expenses e
JOIN users u ON e.payer_id = u.id
JOIN groups g ON e.group_id = g.id
LEFT JOIN expense_participants ep ON e.id = ep.expense_id
GROUP BY e.id, e.description, e.amount, e.currency, e.category, e.created_at, u.name, g.name;

-- Grant permissions (adjust as needed for your setup)
-- GRANT ALL PRIVILEGES ON splitwise.* TO 'splitwise_user'@'localhost' IDENTIFIED BY 'splitwise_password';
-- FLUSH PRIVILEGES;
