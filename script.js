// SplitWise Web Application - JavaScript
class SplitWiseApp {
    constructor() {
        this.users = [];
        this.groups = [];
        this.expenses = [];
        this.currentTab = 'dashboard';
        
        this.init();
    }
    
    init() {
        this.loadSampleData();
        this.setupEventListeners();
        this.updateDashboard();
        this.renderAllTabs();
    }
    
    loadSampleData() {
        // Sample users
        this.users = [
            { id: 1, name: 'John Doe', email: 'john@example.com' },
            { id: 2, name: 'Jane Smith', email: 'jane@example.com' },
            { id: 3, name: 'Bob Johnson', email: 'bob@example.com' },
            { id: 4, name: 'Alice Brown', email: 'alice@example.com' }
        ];
        
        // Sample groups
        this.groups = [
            { id: 1, name: 'Roommates', description: 'Apartment expenses' },
            { id: 2, name: 'Trip to Europe', description: 'Vacation expenses' },
            { id: 3, name: 'Office Lunch', description: 'Team lunch expenses' }
        ];
        
        // Sample expenses
        this.expenses = [
            {
                id: 1,
                description: 'Grocery shopping',
                amount: 1200.00,
                currency: 'INR',
                payerId: 1,
                groupId: 1,
                date: new Date('2024-01-15')
            },
            {
                id: 2,
                description: 'Electricity bill',
                amount: 2500.00,
                currency: 'INR',
                payerId: 2,
                groupId: 1,
                date: new Date('2024-01-16')
            },
            {
                id: 3,
                description: 'Uber ride',
                amount: 350.00,
                currency: 'INR',
                payerId: 3,
                groupId: 1,
                date: new Date('2024-01-17')
            },
            {
                id: 4,
                description: 'Restaurant dinner',
                amount: 1800.00,
                currency: 'INR',
                payerId: 1,
                groupId: 2,
                date: new Date('2024-01-18')
            }
        ];
    }
    
    setupEventListeners() {
        // Tab navigation
        document.querySelectorAll('.nav-btn').forEach(btn => {
            btn.addEventListener('click', (e) => {
                const tab = e.currentTarget.dataset.tab;
                this.switchTab(tab);
            });
        });
        
        // Add buttons
        document.getElementById('add-expense-btn').addEventListener('click', () => {
            this.showAddExpenseForm();
        });
        
        document.getElementById('add-user-btn').addEventListener('click', () => {
            this.showAddUserForm();
        });
        
        document.getElementById('add-group-btn').addEventListener('click', () => {
            this.showAddGroupForm();
        });
        
        // Cancel buttons
        document.getElementById('cancel-expense').addEventListener('click', () => {
            this.hideAddExpenseForm();
        });
        
        document.getElementById('cancel-user').addEventListener('click', () => {
            this.hideAddUserForm();
        });
        
        document.getElementById('cancel-group').addEventListener('click', () => {
            this.hideAddGroupForm();
        });
        
        // Form submissions
        document.getElementById('expense-form').addEventListener('submit', (e) => {
            e.preventDefault();
            this.addExpense();
        });
        
        document.getElementById('user-form').addEventListener('submit', (e) => {
            e.preventDefault();
            this.addUser();
        });
        
        document.getElementById('group-form').addEventListener('submit', (e) => {
            e.preventDefault();
            this.addGroup();
        });
        
        // Search and filter
        document.getElementById('expense-search').addEventListener('input', (e) => {
            this.filterExpenses();
        });
        
        document.getElementById('expense-filter').addEventListener('change', (e) => {
            this.filterExpenses();
        });
        
        document.getElementById('user-search').addEventListener('input', (e) => {
            this.filterUsers();
        });
        
        document.getElementById('group-search').addEventListener('input', (e) => {
            this.filterGroups();
        });
    }
    
    switchTab(tabName) {
        // Update navigation
        document.querySelectorAll('.nav-btn').forEach(btn => {
            btn.classList.remove('active');
        });
        document.querySelector(`[data-tab="${tabName}"]`).classList.add('active');
        
        // Update content
        document.querySelectorAll('.tab-content').forEach(content => {
            content.classList.remove('active');
        });
        document.getElementById(tabName).classList.add('active');
        
        this.currentTab = tabName;
        
        // Update tab content
        this.renderAllTabs();
    }
    
    renderAllTabs() {
        this.updateDashboard();
        this.renderExpenses();
        this.renderUsers();
        this.renderGroups();
        this.updateAnalytics();
    }
    
    updateDashboard() {
        const totalExpenses = this.expenses.reduce((sum, expense) => sum + expense.amount, 0);
        const expenseCount = this.expenses.length;
        const userCount = this.users.length;
        const groupCount = this.groups.length;
        
        // Add animation to stats
        this.animateValue('total-expenses', 0, totalExpenses, 1000, '₹');
        this.animateValue('expense-count', 0, expenseCount, 500);
        this.animateValue('user-count', 0, userCount, 500);
        this.animateValue('group-count', 0, groupCount, 500);
        
        this.renderRecentExpenses();
    }
    
    animateValue(elementId, start, end, duration, prefix = '') {
        const element = document.getElementById(elementId);
        const startTime = performance.now();
        
        const animate = (currentTime) => {
            const elapsed = currentTime - startTime;
            const progress = Math.min(elapsed / duration, 1);
            const current = start + (end - start) * progress;
            
            element.textContent = prefix + current.toFixed(2);
            
            if (progress < 1) {
                requestAnimationFrame(animate);
            }
        };
        
        requestAnimationFrame(animate);
    }
    
    renderRecentExpenses() {
        const container = document.getElementById('recent-expenses-list');
        const recentExpenses = this.expenses
            .sort((a, b) => new Date(b.date) - new Date(a.date))
            .slice(0, 5);
        
        if (recentExpenses.length === 0) {
            container.innerHTML = '<p class="no-data">No expenses yet. Add your first expense!</p>';
            return;
        }
        
        container.innerHTML = recentExpenses.map(expense => {
            const payer = this.users.find(u => u.id === expense.payerId);
            const group = this.groups.find(g => g.id === expense.groupId);
            return `
                <div class="expense-item" style="padding: 1rem; border-bottom: 1px solid #e9ecef; display: flex; justify-content: space-between; align-items: center;">
                    <div>
                        <strong>${expense.description}</strong>
                        <div style="color: #666; font-size: 0.9rem;">
                            ${payer.name} • ${group.name}
                        </div>
                    </div>
                    <div style="text-align: right;">
                        <strong>${this.getCurrencySymbol(expense.currency)}${expense.amount.toFixed(2)} ${expense.currency}</strong>
                        <div style="color: #666; font-size: 0.8rem;">
                            ${new Date(expense.date).toLocaleDateString()}
                        </div>
                    </div>
                </div>
            `;
        }).join('');
    }
    
    showAddExpenseForm() {
        document.getElementById('add-expense-form').style.display = 'block';
        this.populateExpenseForm();
    }
    
    hideAddExpenseForm() {
        document.getElementById('add-expense-form').style.display = 'none';
        document.getElementById('expense-form').reset();
    }
    
    populateExpenseForm() {
        const payerSelect = document.getElementById('expense-payer');
        const groupSelect = document.getElementById('expense-group');
        const filterSelect = document.getElementById('expense-filter');
        
        // Populate payer options
        payerSelect.innerHTML = '<option value="">Select Payer</option>' +
            this.users.map(user => `<option value="${user.id}">${user.name}</option>`).join('');
        
        // Populate group options
        groupSelect.innerHTML = '<option value="">Select Group</option>' +
            this.groups.map(group => `<option value="${group.id}">${group.name}</option>`).join('');
        
        // Populate filter options
        filterSelect.innerHTML = '<option value="">All Groups</option>' +
            this.groups.map(group => `<option value="${group.id}">${group.name}</option>`).join('');
    }
    
    addExpense() {
        const description = document.getElementById('expense-description').value;
        const amount = parseFloat(document.getElementById('expense-amount').value);
        const currency = document.getElementById('expense-currency').value;
        const payerId = parseInt(document.getElementById('expense-payer').value);
        const groupId = parseInt(document.getElementById('expense-group').value);
        
        if (!description || !amount || !payerId || !groupId) {
            this.showToast('Please fill in all fields', 'error');
            return;
        }
        
        const newExpense = {
            id: Date.now(),
            description,
            amount,
            currency,
            payerId,
            groupId,
            date: new Date()
        };
        
        this.expenses.push(newExpense);
        this.hideAddExpenseForm();
        this.updateDashboard();
        this.renderExpenses();
        this.updateAnalytics();
        this.showToast('Expense added successfully!', 'success');
    }
    
    renderExpenses() {
        const tbody = document.getElementById('expenses-tbody');
        const searchTerm = document.getElementById('expense-search').value.toLowerCase();
        const filterGroup = document.getElementById('expense-filter').value;
        
        let filteredExpenses = this.expenses;
        
        if (searchTerm) {
            filteredExpenses = filteredExpenses.filter(expense => 
                expense.description.toLowerCase().includes(searchTerm)
            );
        }
        
        if (filterGroup) {
            filteredExpenses = filteredExpenses.filter(expense => 
                expense.groupId === parseInt(filterGroup)
            );
        }
        
        if (filteredExpenses.length === 0) {
            tbody.innerHTML = '<tr><td colspan="7" class="no-data">No expenses found</td></tr>';
            return;
        }
        
        tbody.innerHTML = filteredExpenses.map(expense => {
            const payer = this.users.find(u => u.id === expense.payerId);
            const group = this.groups.find(g => g.id === expense.groupId);
            
            return `
                <tr class="fade-in">
                    <td>${expense.description}</td>
                    <td>${this.getCurrencySymbol(expense.currency)}${expense.amount.toFixed(2)}</td>
                    <td>${expense.currency}</td>
                    <td>${payer.name}</td>
                    <td>${group.name}</td>
                    <td>${new Date(expense.date).toLocaleDateString()}</td>
                    <td>
                        <button class="btn btn-danger" onclick="app.deleteExpense(${expense.id})" style="padding: 0.25rem 0.5rem; font-size: 0.8rem;">
                            <i class="fas fa-trash"></i>
                        </button>
                    </td>
                </tr>
            `;
        }).join('');
    }
    
    deleteExpense(expenseId) {
        if (confirm('Are you sure you want to delete this expense?')) {
            this.expenses = this.expenses.filter(e => e.id !== expenseId);
            this.updateDashboard();
            this.renderExpenses();
            this.updateAnalytics();
            this.showToast('Expense deleted successfully!', 'success');
        }
    }
    
    filterExpenses() {
        this.renderExpenses();
    }
    
    showAddUserForm() {
        document.getElementById('add-user-form').style.display = 'block';
    }
    
    hideAddUserForm() {
        document.getElementById('add-user-form').style.display = 'none';
        document.getElementById('user-form').reset();
    }
    
    addUser() {
        const name = document.getElementById('user-name').value;
        const email = document.getElementById('user-email').value;
        
        if (!name || !email) {
            this.showToast('Please fill in all fields', 'error');
            return;
        }
        
        if (this.users.some(u => u.email === email)) {
            this.showToast('User with this email already exists', 'error');
            return;
        }
        
        const newUser = {
            id: Date.now(),
            name,
            email
        };
        
        this.users.push(newUser);
        this.hideAddUserForm();
        this.updateDashboard();
        this.renderUsers();
        this.populateExpenseForm();
        this.showToast('User added successfully!', 'success');
    }
    
    renderUsers() {
        const container = document.getElementById('users-grid');
        const searchTerm = document.getElementById('user-search').value.toLowerCase();
        
        let filteredUsers = this.users;
        if (searchTerm) {
            filteredUsers = this.users.filter(user => 
                user.name.toLowerCase().includes(searchTerm) ||
                user.email.toLowerCase().includes(searchTerm)
            );
        }
        
        if (filteredUsers.length === 0) {
            container.innerHTML = '<div class="no-data">No users found</div>';
            return;
        }
        
        container.innerHTML = filteredUsers.map(user => `
            <div class="user-card">
                <h4>${user.name}</h4>
                <p>${user.email}</p>
                <div class="card-actions">
                    <button class="btn btn-danger" onclick="app.deleteUser(${user.id})" style="padding: 0.25rem 0.5rem; font-size: 0.8rem;">
                        <i class="fas fa-trash"></i> Delete
                    </button>
                </div>
            </div>
        `).join('');
    }
    
    deleteUser(userId) {
        if (this.expenses.some(e => e.payerId === userId)) {
            this.showToast('Cannot delete user with existing expenses', 'error');
            return;
        }
        
        if (confirm('Are you sure you want to delete this user?')) {
            this.users = this.users.filter(u => u.id !== userId);
            this.updateDashboard();
            this.renderUsers();
            this.populateExpenseForm();
            this.showToast('User deleted successfully!', 'success');
        }
    }
    
    filterUsers() {
        this.renderUsers();
    }
    
    showAddGroupForm() {
        document.getElementById('add-group-form').style.display = 'block';
    }
    
    hideAddGroupForm() {
        document.getElementById('add-group-form').style.display = 'none';
        document.getElementById('group-form').reset();
    }
    
    addGroup() {
        const name = document.getElementById('group-name').value;
        const description = document.getElementById('group-description').value;
        
        if (!name || !description) {
            this.showToast('Please fill in all fields', 'error');
            return;
        }
        
        if (this.groups.some(g => g.name === name)) {
            this.showToast('Group with this name already exists', 'error');
            return;
        }
        
        const newGroup = {
            id: Date.now(),
            name,
            description
        };
        
        this.groups.push(newGroup);
        this.hideAddGroupForm();
        this.updateDashboard();
        this.renderGroups();
        this.populateExpenseForm();
        this.showToast('Group added successfully!', 'success');
    }
    
    renderGroups() {
        const container = document.getElementById('groups-grid');
        const searchTerm = document.getElementById('group-search').value.toLowerCase();
        
        let filteredGroups = this.groups;
        if (searchTerm) {
            filteredGroups = this.groups.filter(group => 
                group.name.toLowerCase().includes(searchTerm) ||
                group.description.toLowerCase().includes(searchTerm)
            );
        }
        
        if (filteredGroups.length === 0) {
            container.innerHTML = '<div class="no-data">No groups found</div>';
            return;
        }
        
        container.innerHTML = filteredGroups.map(group => `
            <div class="group-card">
                <h4>${group.name}</h4>
                <p>${group.description}</p>
                <div class="card-actions">
                    <button class="btn btn-danger" onclick="app.deleteGroup(${group.id})" style="padding: 0.25rem 0.5rem; font-size: 0.8rem;">
                        <i class="fas fa-trash"></i> Delete
                    </button>
                </div>
            </div>
        `).join('');
    }
    
    deleteGroup(groupId) {
        if (this.expenses.some(e => e.groupId === groupId)) {
            this.showToast('Cannot delete group with existing expenses', 'error');
            return;
        }
        
        if (confirm('Are you sure you want to delete this group?')) {
            this.groups = this.groups.filter(g => g.id !== groupId);
            this.updateDashboard();
            this.renderGroups();
            this.populateExpenseForm();
            this.showToast('Group deleted successfully!', 'success');
        }
    }
    
    filterGroups() {
        this.renderGroups();
    }
    
    updateAnalytics() {
        const totalExpenses = this.expenses.reduce((sum, expense) => sum + expense.amount, 0);
        const averageExpense = this.expenses.length > 0 ? totalExpenses / this.expenses.length : 0;
        const expenseCount = this.expenses.length;
        
        document.getElementById('analytics-total').textContent = `$${totalExpenses.toFixed(2)}`;
        document.getElementById('analytics-average').textContent = `$${averageExpense.toFixed(2)}`;
        document.getElementById('analytics-count').textContent = expenseCount;
        
        this.renderTopPayers();
        this.renderCurrencyBreakdown();
        this.renderGroupAnalysis();
    }
    
    renderTopPayers() {
        const container = document.getElementById('top-payers');
        const payerTotals = {};
        
        this.expenses.forEach(expense => {
            const payer = this.users.find(u => u.id === expense.payerId);
            if (payer) {
                payerTotals[payer.name] = (payerTotals[payer.name] || 0) + expense.amount;
            }
        });
        
        const sortedPayers = Object.entries(payerTotals)
            .sort((a, b) => b[1] - a[1])
            .slice(0, 5);
        
        if (sortedPayers.length === 0) {
            container.innerHTML = '<div class="no-data">No data available</div>';
            return;
        }
        
        container.innerHTML = sortedPayers.map(([name, amount]) => `
            <div class="list-item">
                <span class="name">${name}</span>
                <span class="value">$${amount.toFixed(2)}</span>
            </div>
        `).join('');
    }
    
    renderCurrencyBreakdown() {
        const container = document.getElementById('currency-breakdown');
        const currencyTotals = {};
        
        this.expenses.forEach(expense => {
            currencyTotals[expense.currency] = (currencyTotals[expense.currency] || 0) + expense.amount;
        });
        
        const sortedCurrencies = Object.entries(currencyTotals)
            .sort((a, b) => b[1] - a[1]);
        
        if (sortedCurrencies.length === 0) {
            container.innerHTML = '<div class="no-data">No data available</div>';
            return;
        }
        
        container.innerHTML = sortedCurrencies.map(([currency, amount]) => `
            <div class="list-item">
                <span class="name">${currency}</span>
                <span class="value">$${amount.toFixed(2)}</span>
            </div>
        `).join('');
    }
    
    renderGroupAnalysis() {
        const container = document.getElementById('group-analysis');
        const groupTotals = {};
        
        this.expenses.forEach(expense => {
            const group = this.groups.find(g => g.id === expense.groupId);
            if (group) {
                groupTotals[group.name] = (groupTotals[group.name] || 0) + expense.amount;
            }
        });
        
        const sortedGroups = Object.entries(groupTotals)
            .sort((a, b) => b[1] - a[1]);
        
        if (sortedGroups.length === 0) {
            container.innerHTML = '<div class="no-data">No data available</div>';
            return;
        }
        
        container.innerHTML = sortedGroups.map(([name, amount]) => `
            <div class="list-item">
                <span class="name">${name}</span>
                <span class="value">$${amount.toFixed(2)}</span>
            </div>
        `).join('');
    }
    
    getCurrencySymbol(currency) {
        const symbols = {
            'INR': '₹',
            'USD': '$',
            'EUR': '€',
            'GBP': '£',
            'JPY': '¥'
        };
        return symbols[currency] || currency;
    }
    
    showToast(message, type = 'success') {
        const container = document.getElementById('toast-container');
        const toast = document.createElement('div');
        toast.className = `toast ${type} fade-in`;
        toast.textContent = message;
        
        container.appendChild(toast);
        
        setTimeout(() => {
            toast.style.opacity = '0';
            toast.style.transform = 'translateX(100%)';
            setTimeout(() => toast.remove(), 300);
        }, 3000);
    }
    
    addLoadingState(button) {
        const originalText = button.innerHTML;
        button.innerHTML = '<span class="loading"></span> Processing...';
        button.disabled = true;
        
        return () => {
            button.innerHTML = originalText;
            button.disabled = false;
        };
    }
}

// Initialize the application
const app = new SplitWiseApp();
