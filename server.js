const express = require('express');
const sqlite3 = require('sqlite3').verbose();
const cors = require('cors');
const bodyParser = require('body-parser');
const path = require('path');
const crypto = require('crypto');

const app = express();
const PORT = process.env.PORT || 3000;

// Middleware
app.use(cors());
app.use(bodyParser.json());
app.use(express.static('.'));

// Initialize SQLite database
const db = new sqlite3.Database('splitwise.db');

// Create tables
db.serialize(() => {
    // User accounts table (for authentication)
    db.run(`CREATE TABLE IF NOT EXISTS user_accounts (
        id INTEGER PRIMARY KEY AUTOINCREMENT,
        username TEXT UNIQUE NOT NULL,
        password_hash TEXT NOT NULL,
        email TEXT UNIQUE NOT NULL,
        created_at DATETIME DEFAULT CURRENT_TIMESTAMP
    )`);

    // Users table (for expense management - belongs to a user account)
    db.run(`CREATE TABLE IF NOT EXISTS users (
        id INTEGER PRIMARY KEY AUTOINCREMENT,
        name TEXT NOT NULL,
        email TEXT,
        phone TEXT,
        contact_id TEXT,
        user_account_id INTEGER NOT NULL,
        created_at DATETIME DEFAULT CURRENT_TIMESTAMP,
        FOREIGN KEY (user_account_id) REFERENCES user_accounts(id) ON DELETE CASCADE
    )`);

    // Groups table (belongs to a user account)
    db.run(`CREATE TABLE IF NOT EXISTS groups (
        id INTEGER PRIMARY KEY AUTOINCREMENT,
        name TEXT NOT NULL,
        description TEXT,
        split_count INTEGER DEFAULT 1,
        user_account_id INTEGER NOT NULL,
        created_at DATETIME DEFAULT CURRENT_TIMESTAMP,
        FOREIGN KEY (user_account_id) REFERENCES user_accounts(id) ON DELETE CASCADE
    )`);

    // Expenses table
    db.run(`CREATE TABLE IF NOT EXISTS expenses (
        id INTEGER PRIMARY KEY AUTOINCREMENT,
        description TEXT NOT NULL,
        amount REAL NOT NULL,
        currency TEXT NOT NULL,
        payer_id INTEGER NOT NULL,
        group_id INTEGER NOT NULL,
        user_account_id INTEGER NOT NULL,
        created_at DATETIME DEFAULT CURRENT_TIMESTAMP,
        FOREIGN KEY (payer_id) REFERENCES users(id) ON DELETE CASCADE,
        FOREIGN KEY (group_id) REFERENCES groups(id) ON DELETE CASCADE,
        FOREIGN KEY (user_account_id) REFERENCES user_accounts(id) ON DELETE CASCADE
    )`);

    // Sessions table for authentication
    db.run(`CREATE TABLE IF NOT EXISTS sessions (
        id TEXT PRIMARY KEY,
        user_account_id INTEGER NOT NULL,
        expires_at DATETIME NOT NULL,
        created_at DATETIME DEFAULT CURRENT_TIMESTAMP,
        FOREIGN KEY (user_account_id) REFERENCES user_accounts(id) ON DELETE CASCADE
    )`);
});

// Authentication middleware
const authenticateUser = (req, res, next) => {
    const sessionId = req.headers.authorization?.replace('Bearer ', '');
    
    if (!sessionId) {
        return res.status(401).json({ error: 'Authentication required' });
    }
    
    db.get("SELECT * FROM sessions WHERE id = ? AND expires_at > datetime('now')", [sessionId], (err, session) => {
        if (err || !session) {
            return res.status(401).json({ error: 'Invalid or expired session' });
        }
        
        req.userAccountId = session.user_account_id;
        next();
    });
};

// Authentication routes
app.post('/api/auth/register', (req, res) => {
    const { username, password, email } = req.body;
    
    if (!username || !password || !email) {
        return res.status(400).json({ error: 'Username, password, and email are required' });
    }
    
    // Hash password (simple hash for demo - use bcrypt in production)
    const passwordHash = crypto.createHash('sha256').update(password).digest('hex');
    
    db.run("INSERT INTO user_accounts (username, password_hash, email) VALUES (?, ?, ?)", 
        [username, passwordHash, email], function(err) {
        if (err) {
            if (err.message.includes('UNIQUE constraint failed')) {
                return res.status(400).json({ error: 'Username or email already exists' });
            }
            return res.status(500).json({ error: err.message });
        }
        
        // Create session
        const sessionId = crypto.randomUUID();
        const expiresAt = new Date(Date.now() + 24 * 60 * 60 * 1000).toISOString(); // 24 hours
        
        db.run("INSERT INTO sessions (id, user_account_id, expires_at) VALUES (?, ?, ?)", 
            [sessionId, this.lastID, expiresAt], (err) => {
            if (err) {
                return res.status(500).json({ error: err.message });
            }
            
            res.json({ 
                message: 'Registration successful', 
                sessionId,
                userId: this.lastID 
            });
        });
    });
});

app.post('/api/auth/login', (req, res) => {
    const { username, password } = req.body;
    
    if (!username || !password) {
        return res.status(400).json({ error: 'Username and password are required' });
    }
    
    const passwordHash = crypto.createHash('sha256').update(password).digest('hex');
    
    db.get("SELECT * FROM user_accounts WHERE username = ? AND password_hash = ?", 
        [username, passwordHash], (err, user) => {
        if (err || !user) {
            return res.status(401).json({ error: 'Invalid credentials' });
        }
        
        // Create session
        const sessionId = crypto.randomUUID();
        const expiresAt = new Date(Date.now() + 24 * 60 * 60 * 1000).toISOString(); // 24 hours
        
        db.run("INSERT INTO sessions (id, user_account_id, expires_at) VALUES (?, ?, ?)", 
            [sessionId, user.id, expiresAt], (err) => {
            if (err) {
                return res.status(500).json({ error: err.message });
            }
            
            res.json({ 
                message: 'Login successful', 
                sessionId,
                userId: user.id 
            });
        });
    });
});

app.post('/api/auth/logout', authenticateUser, (req, res) => {
    const sessionId = req.headers.authorization?.replace('Bearer ', '');
    
    db.run("DELETE FROM sessions WHERE id = ?", [sessionId], (err) => {
        if (err) {
            return res.status(500).json({ error: err.message });
        }
        res.json({ message: 'Logout successful' });
    });
});

// API Routes (all require authentication)

// Users
app.get('/api/users', authenticateUser, (req, res) => {
    db.all("SELECT * FROM users WHERE user_account_id = ? ORDER BY created_at DESC", 
        [req.userAccountId], (err, rows) => {
        if (err) {
            res.status(500).json({ error: err.message });
            return;
        }
        res.json(rows);
    });
});

app.post('/api/users', authenticateUser, (req, res) => {
    const { name, email, phone, contactId } = req.body;
    if (!name) {
        res.status(400).json({ error: 'Name is required' });
        return;
    }
    
    db.run("INSERT INTO users (name, email, phone, contact_id, user_account_id) VALUES (?, ?, ?, ?, ?)", 
        [name, email || '', phone || '', contactId || '', req.userAccountId], function(err) {
        if (err) {
            res.status(500).json({ error: err.message });
            return;
        }
        res.json({ id: this.lastID, name, email: email || '', phone: phone || '', contactId: contactId || '' });
    });
});

app.delete('/api/users/:id', authenticateUser, (req, res) => {
    const userId = req.params.id;
    
    // Check if user has expenses
    db.get("SELECT COUNT(*) as count FROM expenses WHERE payer_id = ? AND user_account_id = ?", 
        [userId, req.userAccountId], (err, row) => {
        if (err) {
            res.status(500).json({ error: err.message });
            return;
        }
        
        if (row.count > 0) {
            res.status(400).json({ error: 'Cannot delete user with existing expenses' });
            return;
        }
        
        db.run("DELETE FROM users WHERE id = ? AND user_account_id = ?", 
            [userId, req.userAccountId], function(err) {
            if (err) {
                res.status(500).json({ error: err.message });
                return;
            }
            res.json({ message: 'User deleted successfully' });
        });
    });
});

// Groups
app.get('/api/groups', authenticateUser, (req, res) => {
    db.all("SELECT * FROM groups WHERE user_account_id = ? ORDER BY created_at DESC", 
        [req.userAccountId], (err, rows) => {
        if (err) {
            res.status(500).json({ error: err.message });
            return;
        }
        res.json(rows);
    });
});

app.post('/api/groups', authenticateUser, (req, res) => {
    const { name, description, splitCount } = req.body;
    if (!name) {
        res.status(400).json({ error: 'Name is required' });
        return;
    }
    
    db.run("INSERT INTO groups (name, description, split_count, user_account_id) VALUES (?, ?, ?, ?)", 
        [name, description || '', splitCount || 1, req.userAccountId], function(err) {
        if (err) {
            res.status(500).json({ error: err.message });
            return;
        }
        res.json({ id: this.lastID, name, description: description || '', splitCount: splitCount || 1 });
    });
});

app.delete('/api/groups/:id', authenticateUser, (req, res) => {
    const groupId = req.params.id;
    
    // Check if group has expenses
    db.get("SELECT COUNT(*) as count FROM expenses WHERE group_id = ? AND user_account_id = ?", 
        [groupId, req.userAccountId], (err, row) => {
        if (err) {
            res.status(500).json({ error: err.message });
            return;
        }
        
        if (row.count > 0) {
            res.status(400).json({ error: 'Cannot delete group with existing expenses' });
            return;
        }
        
        db.run("DELETE FROM groups WHERE id = ? AND user_account_id = ?", 
            [groupId, req.userAccountId], function(err) {
            if (err) {
                res.status(500).json({ error: err.message });
                return;
            }
            res.json({ message: 'Group deleted successfully' });
        });
    });
});

// Expenses
app.get('/api/expenses', authenticateUser, (req, res) => {
    const query = `
        SELECT e.*, u.name as payer_name, g.name as group_name 
        FROM expenses e 
        JOIN users u ON e.payer_id = u.id 
        JOIN groups g ON e.group_id = g.id 
        WHERE e.user_account_id = ?
        ORDER BY e.created_at DESC
    `;
    
    db.all(query, [req.userAccountId], (err, rows) => {
        if (err) {
            res.status(500).json({ error: err.message });
            return;
        }
        res.json(rows);
    });
});

app.post('/api/expenses', authenticateUser, (req, res) => {
    const { description, amount, currency, payerId, groupId } = req.body;
    if (!description || !amount || !currency || !payerId || !groupId) {
        res.status(400).json({ error: 'All fields are required' });
        return;
    }
    
    // Verify that payer and group belong to the user
    db.get("SELECT COUNT(*) as count FROM users WHERE id = ? AND user_account_id = ?", 
        [payerId, req.userAccountId], (err, payerRow) => {
        if (err || payerRow.count === 0) {
            return res.status(400).json({ error: 'Invalid payer' });
        }
        
        db.get("SELECT COUNT(*) as count FROM groups WHERE id = ? AND user_account_id = ?", 
            [groupId, req.userAccountId], (err, groupRow) => {
            if (err || groupRow.count === 0) {
                return res.status(400).json({ error: 'Invalid group' });
            }
            
            db.run("INSERT INTO expenses (description, amount, currency, payer_id, group_id, user_account_id) VALUES (?, ?, ?, ?, ?, ?)", 
                [description, amount, currency, payerId, groupId, req.userAccountId], function(err) {
                if (err) {
                    res.status(500).json({ error: err.message });
                    return;
                }
                res.json({ 
                    id: this.lastID, 
                    description, 
                    amount, 
                    currency, 
                    payerId, 
                    groupId 
                });
            });
        });
    });
});

app.delete('/api/expenses/:id', authenticateUser, (req, res) => {
    const expenseId = req.params.id;
    
    db.run("DELETE FROM expenses WHERE id = ? AND user_account_id = ?", 
        [expenseId, req.userAccountId], function(err) {
        if (err) {
            res.status(500).json({ error: err.message });
            return;
        }
        res.json({ message: 'Expense deleted successfully' });
    });
});

// Analytics
app.get('/api/analytics', authenticateUser, (req, res) => {
    const queries = {
        totalExpenses: "SELECT SUM(amount) as total FROM expenses WHERE user_account_id = ?",
        expenseCount: "SELECT COUNT(*) as count FROM expenses WHERE user_account_id = ?",
        topPayers: `
            SELECT u.name, SUM(e.amount) as total 
            FROM expenses e 
            JOIN users u ON e.payer_id = u.id 
            WHERE e.user_account_id = ?
            GROUP BY u.id, u.name 
            ORDER BY total DESC 
            LIMIT 5
        `,
        currencyBreakdown: `
            SELECT currency, SUM(amount) as total 
            FROM expenses 
            WHERE user_account_id = ?
            GROUP BY currency 
            ORDER BY total DESC
        `,
        groupAnalysis: `
            SELECT g.name, SUM(e.amount) as total 
            FROM expenses e 
            JOIN groups g ON e.group_id = g.id 
            WHERE e.user_account_id = ?
            GROUP BY g.id, g.name 
            ORDER BY total DESC
        `
    };
    
    const results = {};
    let completed = 0;
    const total = Object.keys(queries).length;
    
    Object.keys(queries).forEach(key => {
        db.all(queries[key], [req.userAccountId], (err, rows) => {
            if (err) {
                res.status(500).json({ error: err.message });
                return;
            }
            results[key] = rows;
            completed++;
            
            if (completed === total) {
                res.json(results);
            }
        });
    });
});

// Serve the login page as default
app.get('/', (req, res) => {
    res.sendFile(path.join(__dirname, 'login.html'));
});

// Serve the main application (protected)
app.get('/index.html', (req, res) => {
    res.sendFile(path.join(__dirname, 'index.html'));
});

// Start server
app.listen(PORT, () => {
    console.log(`🚀 SplitWise Backend running on http://localhost:${PORT}`);
    console.log(`📊 Database: SQLite (splitwise.db)`);
    console.log(`🌐 Frontend: http://localhost:${PORT}`);
});

// Graceful shutdown
process.on('SIGINT', () => {
    console.log('\n🛑 Shutting down server...');
    db.close((err) => {
        if (err) {
            console.error('Error closing database:', err.message);
        } else {
            console.log('✅ Database connection closed.');
        }
        process.exit(0);
    });
});
