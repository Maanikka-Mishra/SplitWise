# SplitWise - Interactive Website 🌐

A modern, interactive web application for expense splitting that runs entirely in your browser - no server required, no data saved!

## ✨ Features

### 🎯 **Core Functionality**
- **Interactive Dashboard**: Real-time expense overview with beautiful statistics
- **Expense Management**: Add, view, search, and filter expenses
- **User Management**: Add and manage users with email validation
- **Group Management**: Create and organize expense groups
- **Advanced Analytics**: Detailed insights and expense breakdowns
- **Responsive Design**: Works perfectly on desktop, tablet, and mobile

### 🚀 **Modern Web Features**
- **No Server Required**: Runs entirely in your browser
- **No Data Persistence**: All data stored in browser memory (refreshes on page reload)
- **Real-time Updates**: Instant updates across all sections
- **Beautiful UI**: Modern gradient design with smooth animations
- **Toast Notifications**: User-friendly feedback for all actions
- **Search & Filter**: Powerful filtering and search capabilities

## 🚀 Quick Start

### **Method 1: Run Scripts**

**Windows:**
```bash
run_website.bat
```

**Unix/Linux/macOS:**
```bash
./run_website.sh
```

### **Method 2: Manual Opening**
Simply double-click `index.html` or open it in any web browser!

### **Method 3: Local Server (Optional)**
For best experience, you can serve it locally:
```bash
# Python 3
python -m http.server 8000

# Python 2
python -m SimpleHTTPServer 8000

# Node.js (if you have it)
npx http-server
```

Then open `http://localhost:8000` in your browser.

## 📱 How to Use

### **Dashboard**
- View total expenses, user count, and group count
- See recent expenses with details
- Beautiful statistics cards with hover effects

### **Expenses**
- **Add Expense**: Click "Add Expense" button to create new expenses
- **View All**: See all expenses in a sortable table
- **Search**: Use the search box to find specific expenses
- **Filter**: Filter expenses by group
- **Delete**: Remove expenses with confirmation

### **Users**
- **Add User**: Create new users with name and email
- **View All**: See all users in a card layout
- **Search**: Find users by name or email
- **Delete**: Remove users (with validation for existing expenses)

### **Groups**
- **Add Group**: Create expense groups with descriptions
- **View All**: See all groups in a card layout
- **Search**: Find groups by name or description
- **Delete**: Remove groups (with validation for existing expenses)

### **Analytics**
- **Expense Summary**: Total, average, and count statistics
- **Top Payers**: See who pays the most
- **Currency Breakdown**: Expenses by currency
- **Group Analysis**: Expenses by group

## 🎨 **Design Features**

### **Modern UI Elements**
- **Gradient Backgrounds**: Beautiful color gradients throughout
- **Card-based Layout**: Clean, organized information display
- **Smooth Animations**: Hover effects and transitions
- **Responsive Grid**: Adapts to any screen size
- **Icon Integration**: Font Awesome icons for better UX

### **Interactive Elements**
- **Tab Navigation**: Smooth switching between sections
- **Form Validation**: Real-time input validation
- **Toast Notifications**: Success/error feedback
- **Search & Filter**: Real-time filtering
- **Confirmation Dialogs**: Safe deletion with confirmations

## 🔧 **Technical Details**

### **Technologies Used**
- **HTML5**: Semantic markup structure
- **CSS3**: Modern styling with flexbox and grid
- **Vanilla JavaScript**: No frameworks, pure JavaScript
- **Font Awesome**: Icons for better UX
- **Responsive Design**: Mobile-first approach

### **Browser Compatibility**
- ✅ Chrome 60+
- ✅ Firefox 55+
- ✅ Safari 12+
- ✅ Edge 79+
- ✅ Mobile browsers

### **Data Storage**
- **In-Memory Only**: All data stored in JavaScript variables
- **No Persistence**: Data lost on page refresh
- **No Server**: Completely client-side application
- **No Cookies**: No tracking or data collection

## 📊 **Sample Data Included**

The website comes pre-loaded with sample data:

### **Users**
- John Doe (john@example.com)
- Jane Smith (jane@example.com)
- Bob Johnson (bob@example.com)
- Alice Brown (alice@example.com)

### **Groups**
- Roommates (Apartment expenses)
- Trip to Europe (Vacation expenses)
- Office Lunch (Team lunch expenses)

### **Sample Expenses**
- Grocery shopping ($50.00 USD)
- Electricity bill ($80.00 USD)
- Uber ride ($25.50 USD)
- Restaurant dinner (€75.00 EUR)

## 🎯 **Perfect For**

- **Quick Expense Splitting**: Fast calculations without setup
- **Demonstrations**: Show expense splitting concepts
- **Learning**: Understand how expense splitting works
- **Prototyping**: Test ideas before building full applications
- **Offline Use**: Works without internet connection
- **Temporary Tracking**: Short-term expense management

## 🚀 **Advantages**

- ✅ **No Installation**: Just open in browser
- ✅ **No Dependencies**: Pure HTML, CSS, JavaScript
- ✅ **No Server Required**: Runs entirely client-side
- ✅ **No Data Storage**: Privacy-friendly, no data saved
- ✅ **Cross-Platform**: Works on any device with a browser
- ✅ **Fast Loading**: Instant startup
- ✅ **Modern Design**: Beautiful, responsive interface
- ✅ **Educational**: Clean, readable code

## 🔄 **Data Management**

### **Adding Data**
- All forms include validation
- Duplicate prevention (emails, group names)
- Real-time feedback with toast notifications

### **Viewing Data**
- Multiple view modes (tables, cards, lists)
- Search and filter capabilities
- Responsive layouts for all screen sizes

### **Deleting Data**
- Confirmation dialogs for safety
- Validation to prevent orphaned data
- Immediate UI updates

## 🎮 **Usage Examples**

### **Adding an Expense**
1. Go to "Expenses" tab
2. Click "Add Expense" button
3. Fill in description, amount, currency
4. Select payer and group
5. Click "Add Expense"
6. See instant confirmation and updated dashboard

### **Viewing Analytics**
1. Go to "Analytics" tab
2. View expense summary statistics
3. See top payers and currency breakdown
4. Analyze group spending patterns

### **Managing Users**
1. Go to "Users" tab
2. Click "Add User" to create new users
3. Search users by name or email
4. Delete users (with validation)

## 🆘 **Troubleshooting**

**Website won't load:**
- Make sure all files (index.html, styles.css, script.js) are in the same folder
- Try opening index.html directly in your browser
- Check browser console for errors

**Features not working:**
- Ensure JavaScript is enabled in your browser
- Check that all files are present and accessible
- Try refreshing the page

**Data not saving:**
- This is intentional! Data is stored in browser memory only
- Refresh the page to reset all data
- This ensures privacy and no data persistence

## 🎉 **Enjoy Your Interactive SplitWise Website!**

The website provides a complete expense splitting experience with a modern, beautiful interface. Perfect for quick calculations, demonstrations, or learning about expense splitting concepts!

---

**Built with ❤️ using pure HTML, CSS, and JavaScript - no frameworks required!**

