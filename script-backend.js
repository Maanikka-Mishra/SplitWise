// SplitWise Web Application - Backend Connected Version
class SplitWiseApp {
    constructor() {
        this.users = [];
        this.groups = [];
        this.expenses = [];
        this.currentTab = 'dashboard';
        this.apiBase = 'http://localhost:3000/api';
        this.sessionId = localStorage.getItem('sessionId');
        this.userId = localStorage.getItem('userId');
        
        this.init();
    }
    
    async init() {
        // Check authentication
        if (!this.sessionId || !this.userId) {
            window.location.href = '/login.html';
            return;
        }
        
        await this.loadDataFromBackend();
        this.setupEventListeners();
        this.updateDashboard();
        this.renderAllTabs();
        this.updateUserWelcome();
    }
    
    async loadDataFromBackend() {
        try {
            const headers = {
                'Authorization': `Bearer ${this.sessionId}`,
                'Content-Type': 'application/json'
            };
            
            // Load users
            const usersResponse = await fetch(`${this.apiBase}/users`, { headers });
            if (usersResponse.status === 401) {
                this.logout();
                return;
            }
            this.users = await usersResponse.json();
            
            // Load groups
            const groupsResponse = await fetch(`${this.apiBase}/groups`, { headers });
            if (groupsResponse.status === 401) {
                this.logout();
                return;
            }
            this.groups = await groupsResponse.json();
            
            // Load expenses
            const expensesResponse = await fetch(`${this.apiBase}/expenses`, { headers });
            if (expensesResponse.status === 401) {
                this.logout();
                return;
            }
            this.expenses = await expensesResponse.json();
            
            console.log('✅ Data loaded from backend');
        } catch (error) {
            console.error('❌ Error loading data from backend:', error);
            this.showToast('Error connecting to backend. Using offline mode.', 'warning');
        }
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
        
        // Contact access button
        document.getElementById('access-contacts-btn').addEventListener('click', () => {
            this.showContactSelection();
        });
        
        // Contact selection
        document.getElementById('cancel-contact-selection').addEventListener('click', () => {
            this.hideContactSelection();
        });
        
        document.getElementById('add-selected-contacts').addEventListener('click', () => {
            this.addSelectedContacts();
        });
        
        document.getElementById('contact-search').addEventListener('input', (e) => {
            this.filterContacts();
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
        
        // Logout button
        document.getElementById('logout-btn').addEventListener('click', () => {
            this.logout();
        });
    }
    
    async logout() {
        try {
            await fetch(`${this.apiBase}/auth/logout`, {
                method: 'POST',
                headers: {
                    'Authorization': `Bearer ${this.sessionId}`,
                    'Content-Type': 'application/json'
                }
            });
        } catch (error) {
            console.error('Logout error:', error);
        } finally {
            localStorage.removeItem('sessionId');
            localStorage.removeItem('userId');
            window.location.href = '/login.html';
        }
    }
    
    updateUserWelcome() {
        const welcomeElement = document.getElementById('user-welcome');
        welcomeElement.textContent = `Welcome, User #${this.userId}!`;
    }
    
    showContactSelection() {
        document.getElementById('contact-selection').style.display = 'block';
        this.loadContacts();
    }
    
    hideContactSelection() {
        document.getElementById('contact-selection').style.display = 'none';
        this.selectedContacts = [];
        this.updateContactSelectionUI();
    }
    
    async loadContacts() {
        try {
            // Check if contacts API is available
            if (navigator.contacts) {
                const contacts = await navigator.contacts.select(['name', 'email', 'tel'], { multiple: true });
                this.contacts = contacts.map(contact => ({
                    name: contact.name?.[0] || 'Unknown',
                    email: contact.email?.[0] || '',
                    phone: contact.tel?.[0] || '',
                    contactId: contact.id || Date.now().toString()
                }));
            } else {
                // Fallback: Show demo contacts
                this.contacts = [
                    { name: 'John Doe', email: 'john@example.com', phone: '+1234567890', contactId: '1' },
                    { name: 'Jane Smith', email: 'jane@example.com', phone: '+1234567891', contactId: '2' },
                    { name: 'Bob Johnson', email: 'bob@example.com', phone: '+1234567892', contactId: '3' },
                    { name: 'Alice Brown', email: 'alice@example.com', phone: '+1234567893', contactId: '4' },
                    { name: 'Charlie Wilson', email: 'charlie@example.com', phone: '+1234567894', contactId: '5' }
                ];
            }
            
            this.selectedContacts = [];
            this.renderContacts();
        } catch (error) {
            console.error('Error loading contacts:', error);
            this.showToast('Error accessing contacts. Using demo contacts.', 'warning');
            // Load demo contacts
            this.contacts = [
                { name: 'John Doe', email: 'john@example.com', phone: '+1234567890', contactId: '1' },
                { name: 'Jane Smith', email: 'jane@example.com', phone: '+1234567891', contactId: '2' },
                { name: 'Bob Johnson', email: 'bob@example.com', phone: '+1234567892', contactId: '3' },
                { name: 'Alice Brown', email: 'alice@example.com', phone: '+1234567893', contactId: '4' },
                { name: 'Charlie Wilson', email: 'charlie@example.com', phone: '+1234567894', contactId: '5' }
            ];
            this.selectedContacts = [];
            this.renderContacts();
        }
    }
    
    renderContacts() {
        const container = document.getElementById('contacts-list');
        const searchTerm = document.getElementById('contact-search').value.toLowerCase();
        
        let filteredContacts = this.contacts;
        if (searchTerm) {
            filteredContacts = this.contacts.filter(contact => 
                contact.name.toLowerCase().includes(searchTerm) ||
                contact.email.toLowerCase().includes(searchTerm) ||
                contact.phone.includes(searchTerm)
            );
        }
        
        container.innerHTML = filteredContacts.map(contact => {
            const isSelected = this.selectedContacts.some(selected => selected.contactId === contact.contactId);
            return `
                <div class="contact-card ${isSelected ? 'selected' : ''}" 
                     data-contact-id="${contact.contactId}"
                     onclick="app.toggleContactSelection('${contact.contactId}')">
                    <h4>${contact.name}</h4>
                    <p>${contact.email}</p>
                    <p>${contact.phone}</p>
                </div>
            `;
        }).join('');
    }
    
    toggleContactSelection(contactId) {
        const contact = this.contacts.find(c => c.contactId === contactId);
        if (!contact) return;
        
        const index = this.selectedContacts.findIndex(c => c.contactId === contactId);
        if (index > -1) {
            this.selectedContacts.splice(index, 1);
        } else {
            this.selectedContacts.push(contact);
        }
        
        this.updateContactSelectionUI();
        this.renderContacts();
    }
    
    updateContactSelectionUI() {
        const addButton = document.getElementById('add-selected-contacts');
        addButton.disabled = this.selectedContacts.length === 0;
        addButton.textContent = this.selectedContacts.length > 0 
            ? `Add Selected Contacts (${this.selectedContacts.length})` 
            : 'Add Selected Contacts';
    }
    
    filterContacts() {
        this.renderContacts();
    }
    
    async addSelectedContacts() {
        if (this.selectedContacts.length === 0) return;
        
        const submitBtn = document.getElementById('add-selected-contacts');
        const resetLoading = this.addLoadingState(submitBtn);
        
        try {
            for (const contact of this.selectedContacts) {
                const response = await fetch(`${this.apiBase}/users`, {
                    method: 'POST',
                    headers: {
                        'Authorization': `Bearer ${this.sessionId}`,
                        'Content-Type': 'application/json',
                    },
                    body: JSON.stringify({
                        name: contact.name,
                        email: contact.email,
                        phone: contact.phone,
                        contactId: contact.contactId
                    })
                });
                
                if (response.ok) {
                    const newUser = await response.json();
                    this.users.unshift(newUser);
                }
            }
            
            this.hideContactSelection();
            this.updateDashboard();
            this.renderUsers();
            this.populateExpenseForm();
            this.showToast(`${this.selectedContacts.length} contacts added successfully!`, 'success');
        } catch (error) {
            this.showToast('Error adding contacts', 'error');
        } finally {
            resetLoading();
        }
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
            .sort((a, b) => new Date(b.created_at) - new Date(a.created_at))
            .slice(0, 5);
        
        if (recentExpenses.length === 0) {
            container.innerHTML = '<p class="no-data">No expenses yet. Add your first expense!</p>';
            return;
        }
        
        container.innerHTML = recentExpenses.map(expense => {
            return `
                <div class="expense-item fade-in" style="padding: 1rem; border-bottom: 1px solid #e9ecef; display: flex; justify-content: space-between; align-items: center;">
                    <div>
                        <strong>${expense.description}</strong>
                        <div style="color: #666; font-size: 0.9rem;">
                            ${expense.payer_name} • ${expense.group_name}
                        </div>
                    </div>
                    <div style="text-align: right;">
                        <strong>${this.getCurrencySymbol(expense.currency)}${expense.amount.toFixed(2)} ${expense.currency}</strong>
                        <div style="color: #666; font-size: 0.8rem;">
                            ${new Date(expense.created_at).toLocaleDateString()}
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
    
    async addExpense() {
        const description = document.getElementById('expense-description').value;
        const amount = parseFloat(document.getElementById('expense-amount').value);
        const currency = document.getElementById('expense-currency').value;
        const payerId = parseInt(document.getElementById('expense-payer').value);
        const groupId = parseInt(document.getElementById('expense-group').value);
        
        if (!description || !amount || !payerId || !groupId) {
            this.showToast('Please fill in all fields', 'error');
            return;
        }
        
        const submitBtn = document.querySelector('#expense-form button[type="submit"]');
        const resetLoading = this.addLoadingState(submitBtn);
        
        try {
            const response = await fetch(`${this.apiBase}/expenses`, {
                method: 'POST',
                headers: {
                    'Authorization': `Bearer ${this.sessionId}`,
                    'Content-Type': 'application/json',
                },
                body: JSON.stringify({
                    description,
                    amount,
                    currency,
                    payerId,
                    groupId
                })
            });
            
            if (response.ok) {
                const newExpense = await response.json();
                this.expenses.unshift(newExpense);
                this.hideAddExpenseForm();
                this.updateDashboard();
                this.renderExpenses();
                this.updateAnalytics();
                this.showToast('Expense added successfully!', 'success');
            } else {
                const error = await response.json();
                this.showToast(error.error || 'Failed to add expense', 'error');
            }
        } catch (error) {
            this.showToast('Error connecting to server', 'error');
        } finally {
            resetLoading();
        }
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
                expense.group_id === parseInt(filterGroup)
            );
        }
        
        if (filteredExpenses.length === 0) {
            tbody.innerHTML = '<tr><td colspan="7" class="no-data">No expenses found</td></tr>';
            return;
        }
        
        tbody.innerHTML = filteredExpenses.map(expense => {
            return `
                <tr class="fade-in">
                    <td>${expense.description}</td>
                    <td>${this.getCurrencySymbol(expense.currency)}${expense.amount.toFixed(2)}</td>
                    <td>${expense.currency}</td>
                    <td>${expense.payer_name}</td>
                    <td>${expense.group_name}</td>
                    <td>${new Date(expense.created_at).toLocaleDateString()}</td>
                    <td>
                        <button class="btn btn-danger" onclick="app.deleteExpense(${expense.id})" style="padding: 0.25rem 0.5rem; font-size: 0.8rem;">
                            <i class="fas fa-trash"></i>
                        </button>
                    </td>
                </tr>
            `;
        }).join('');
    }
    
    async deleteExpense(expenseId) {
        if (confirm('Are you sure you want to delete this expense?')) {
            try {
                const response = await fetch(`${this.apiBase}/expenses/${expenseId}`, {
                    method: 'DELETE',
                    headers: {
                        'Authorization': `Bearer ${this.sessionId}`,
                        'Content-Type': 'application/json'
                    }
                });
                
                if (response.ok) {
                    this.expenses = this.expenses.filter(e => e.id !== expenseId);
                    this.updateDashboard();
                    this.renderExpenses();
                    this.updateAnalytics();
                    this.showToast('Expense deleted successfully!', 'success');
                } else {
                    this.showToast('Failed to delete expense', 'error');
                }
            } catch (error) {
                this.showToast('Error connecting to server', 'error');
            }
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
    
    async addUser() {
        const name = document.getElementById('user-name').value;
        const email = document.getElementById('user-email').value;
        const phone = document.getElementById('user-phone').value;
        
        if (!name) {
            this.showToast('Name is required', 'error');
            return;
        }
        
        const submitBtn = document.querySelector('#user-form button[type="submit"]');
        const resetLoading = this.addLoadingState(submitBtn);
        
        try {
            const response = await fetch(`${this.apiBase}/users`, {
                method: 'POST',
                headers: {
                    'Authorization': `Bearer ${this.sessionId}`,
                    'Content-Type': 'application/json',
                },
                body: JSON.stringify({ name, email, phone })
            });
            
            if (response.ok) {
                const newUser = await response.json();
                this.users.unshift(newUser);
                this.hideAddUserForm();
                this.updateDashboard();
                this.renderUsers();
                this.populateExpenseForm();
                this.showToast('User added successfully!', 'success');
            } else {
                const error = await response.json();
                this.showToast(error.error || 'Failed to add user', 'error');
            }
        } catch (error) {
            this.showToast('Error connecting to server', 'error');
        } finally {
            resetLoading();
        }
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
            <div class="user-card fade-in">
                <h4>${user.name}</h4>
                <p>${user.email || 'No email'}</p>
                <p>${user.phone || 'No phone'}</p>
                <div class="card-actions">
                    <button class="btn btn-danger" onclick="app.deleteUser(${user.id})" style="padding: 0.25rem 0.5rem; font-size: 0.8rem;">
                        <i class="fas fa-trash"></i> Delete
                    </button>
                </div>
            </div>
        `).join('');
    }
    
    async deleteUser(userId) {
        if (confirm('Are you sure you want to delete this user?')) {
            try {
                const response = await fetch(`${this.apiBase}/users/${userId}`, {
                    method: 'DELETE',
                    headers: {
                        'Authorization': `Bearer ${this.sessionId}`,
                        'Content-Type': 'application/json'
                    }
                });
                
                if (response.ok) {
                    this.users = this.users.filter(u => u.id !== userId);
                    this.updateDashboard();
                    this.renderUsers();
                    this.populateExpenseForm();
                    this.showToast('User deleted successfully!', 'success');
                } else {
                    const error = await response.json();
                    this.showToast(error.error || 'Failed to delete user', 'error');
                }
            } catch (error) {
                this.showToast('Error connecting to server', 'error');
            }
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
    
    async addGroup() {
        const name = document.getElementById('group-name').value;
        const description = document.getElementById('group-description').value;
        const splitCount = parseInt(document.getElementById('group-split-count').value);
        
        if (!name) {
            this.showToast('Group name is required', 'error');
            return;
        }
        
        const submitBtn = document.querySelector('#group-form button[type="submit"]');
        const resetLoading = this.addLoadingState(submitBtn);
        
        try {
            const response = await fetch(`${this.apiBase}/groups`, {
                method: 'POST',
                headers: {
                    'Authorization': `Bearer ${this.sessionId}`,
                    'Content-Type': 'application/json',
                },
                body: JSON.stringify({ name, description, splitCount })
            });
            
            if (response.ok) {
                const newGroup = await response.json();
                this.groups.unshift(newGroup);
                this.hideAddGroupForm();
                this.updateDashboard();
                this.renderGroups();
                this.populateExpenseForm();
                this.showToast('Group added successfully!', 'success');
            } else {
                const error = await response.json();
                this.showToast(error.error || 'Failed to add group', 'error');
            }
        } catch (error) {
            this.showToast('Error connecting to server', 'error');
        } finally {
            resetLoading();
        }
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
            <div class="group-card fade-in">
                <h4>${group.name}</h4>
                <p>${group.description}</p>
                <p class="split-info">
                    <i class="fas fa-users"></i> Split with ${group.split_count || 1} people
                </p>
                <div class="card-actions">
                    <button class="btn btn-danger" onclick="app.deleteGroup(${group.id})" style="padding: 0.25rem 0.5rem; font-size: 0.8rem;">
                        <i class="fas fa-trash"></i> Delete
                    </button>
                </div>
            </div>
        `).join('');
    }
    
    async deleteGroup(groupId) {
        if (confirm('Are you sure you want to delete this group?')) {
            try {
                const response = await fetch(`${this.apiBase}/groups/${groupId}`, {
                    method: 'DELETE',
                    headers: {
                        'Authorization': `Bearer ${this.sessionId}`,
                        'Content-Type': 'application/json'
                    }
                });
                
                if (response.ok) {
                    this.groups = this.groups.filter(g => g.id !== groupId);
                    this.updateDashboard();
                    this.renderGroups();
                    this.populateExpenseForm();
                    this.showToast('Group deleted successfully!', 'success');
                } else {
                    const error = await response.json();
                    this.showToast(error.error || 'Failed to delete group', 'error');
                }
            } catch (error) {
                this.showToast('Error connecting to server', 'error');
            }
        }
    }
    
    filterGroups() {
        this.renderGroups();
    }
    
    async updateAnalytics() {
        try {
            const response = await fetch(`${this.apiBase}/analytics`, {
                headers: {
                    'Authorization': `Bearer ${this.sessionId}`,
                    'Content-Type': 'application/json'
                }
            });
            const analytics = await response.json();
            
            // Update analytics display
            const totalExpenses = analytics.totalExpenses[0]?.total || 0;
            const expenseCount = analytics.expenseCount[0]?.count || 0;
            const averageExpense = expenseCount > 0 ? totalExpenses / expenseCount : 0;
            
            document.getElementById('analytics-total').textContent = `₹${totalExpenses.toFixed(2)}`;
            document.getElementById('analytics-average').textContent = `₹${averageExpense.toFixed(2)}`;
            document.getElementById('analytics-count').textContent = expenseCount;
            
            this.renderTopPayers(analytics.topPayers);
            this.renderCurrencyBreakdown(analytics.currencyBreakdown);
            this.renderGroupAnalysis(analytics.groupAnalysis);
        } catch (error) {
            console.error('Error loading analytics:', error);
        }
    }
    
    renderTopPayers(topPayers) {
        const container = document.getElementById('top-payers');
        
        if (topPayers.length === 0) {
            container.innerHTML = '<div class="no-data">No data available</div>';
            return;
        }
        
        container.innerHTML = topPayers.map(payer => `
            <div class="list-item fade-in">
                <span class="name">${payer.name}</span>
                <span class="value">₹${payer.total.toFixed(2)}</span>
            </div>
        `).join('');
    }
    
    renderCurrencyBreakdown(currencyBreakdown) {
        const container = document.getElementById('currency-breakdown');
        
        if (currencyBreakdown.length === 0) {
            container.innerHTML = '<div class="no-data">No data available</div>';
            return;
        }
        
        container.innerHTML = currencyBreakdown.map(currency => `
            <div class="list-item fade-in">
                <span class="name">${currency.currency}</span>
                <span class="value">${this.getCurrencySymbol(currency.currency)}${currency.total.toFixed(2)}</span>
            </div>
        `).join('');
    }
    
    renderGroupAnalysis(groupAnalysis) {
        const container = document.getElementById('group-analysis');
        
        if (groupAnalysis.length === 0) {
            container.innerHTML = '<div class="no-data">No data available</div>';
            return;
        }
        
        container.innerHTML = groupAnalysis.map(group => `
            <div class="list-item fade-in">
                <span class="name">${group.name}</span>
                <span class="value">₹${group.total.toFixed(2)}</span>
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
