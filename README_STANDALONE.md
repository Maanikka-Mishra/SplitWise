# SplitWise - Standalone Console Application 🚀

A simple, dependency-free expense splitting application that runs with just Java - no Maven, no external libraries required!

## ✨ Features

- **User Management**: Add and manage users
- **Group Management**: Create groups for expense sharing
- **Expense Tracking**: Add and view expenses
- **Analytics**: View expense statistics and breakdowns
- **Console Interface**: Clean, easy-to-use text interface
- **No Dependencies**: Uses only standard Java libraries

## 🚀 Quick Start

### Prerequisites
- **Java 11 or later** (that's it!)

### Running the Application

**Windows:**
```bash
# Double-click run_console.bat or run in terminal:
run_console.bat
```

**Unix/Linux/macOS:**
```bash
# Make executable and run:
chmod +x run_console.sh
./run_console.sh
```

**Manual Compilation:**
```bash
# Compile
javac -cp "src/main/java" -d "build" src/main/java/com/splitwise/ConsoleSplitWiseApplication.java

# Run
java -cp "build" com.splitwise.ConsoleSplitWiseApplication
```

## 📱 How to Use

1. **Run the application** using one of the methods above
2. **Choose from the menu:**
   - **Dashboard**: View expense summary and recent expenses
   - **Add Expense**: Create new expenses with payer and group
   - **View Expenses**: See all expenses in a table format
   - **Add User**: Add new users to the system
   - **View Users**: List all users
   - **Add Group**: Create new groups for expense sharing
   - **View Groups**: List all groups
   - **Analytics**: View detailed expense statistics
   - **Exit**: Close the application

## 🎯 Sample Data

The application comes with pre-loaded sample data:
- **4 Users**: John Doe, Jane Smith, Bob Johnson, Alice Brown
- **3 Groups**: Roommates, Trip to Europe, Office Lunch
- **4 Sample Expenses**: Grocery shopping, Electricity bill, Uber ride, Restaurant dinner

## 📊 Features Overview

### Dashboard
- Total expenses amount
- Average expense amount
- User and group counts
- Recent expenses list

### Expense Management
- Add new expenses with description, amount, currency
- Select payer from existing users
- Assign to groups
- View all expenses in organized table

### User Management
- Add new users with name and email
- View all users
- Users are automatically available for expense assignment

### Group Management
- Create groups with name and description
- Groups organize related expenses
- View all groups

### Analytics
- Total and average expense calculations
- Currency breakdown
- Top payers analysis
- Comprehensive expense statistics

## 🔧 Technical Details

- **Language**: Java 11+
- **Dependencies**: None (uses only standard Java libraries)
- **Data Storage**: In-memory (data is lost when application closes)
- **Interface**: Console-based text interface
- **Architecture**: Simple object-oriented design

## 📁 Project Structure

```
SplitWise/
├── src/main/java/com/splitwise/
│   └── ConsoleSplitWiseApplication.java    # Main application
├── run_console.bat                         # Windows run script
├── run_console.sh                          # Unix run script
└── README_STANDALONE.md                     # This file
```

## 🎮 Usage Examples

### Adding an Expense
1. Choose option 2 from main menu
2. Enter expense description: "Dinner at restaurant"
3. Enter amount: 45.50
4. Enter currency: USD
5. Select payer from the list
6. Select group from the list
7. Expense is added and confirmed

### Viewing Analytics
1. Choose option 8 from main menu
2. View total expenses, averages, and breakdowns
3. See top payers and currency analysis

## 🚀 Advantages of This Version

- **No Setup Required**: Just run with Java
- **No Dependencies**: No Maven, no external libraries
- **Fast Startup**: Compiles and runs in seconds
- **Cross-Platform**: Works on Windows, macOS, Linux
- **Educational**: Simple code structure easy to understand
- **Reliable**: No external dependencies to break

## 🔄 Data Persistence

**Note**: This version stores data in memory only. When you close the application, all data is lost. This is perfect for:
- Testing and demonstration
- Learning the concepts
- Quick expense calculations
- Temporary expense tracking

For persistent storage, you would need to add file I/O or database integration.

## 🎯 Perfect For

- **Learning Java**: Clean, simple code structure
- **Quick Calculations**: Fast expense splitting
- **Demonstrations**: Easy to show expense splitting concepts
- **Prototyping**: Test ideas before building full applications
- **Offline Use**: No internet required

## 🆘 Troubleshooting

**"Java not found" error:**
- Install Java 11 or later
- Make sure Java is in your PATH
- Restart your terminal/command prompt

**Compilation errors:**
- Make sure you're in the project directory
- Check that Java is properly installed
- Verify file paths are correct

**Application won't start:**
- Check that compilation was successful
- Make sure you're using the correct run script for your OS
- Verify Java version compatibility

---

**Enjoy your simple, dependency-free SplitWise application! 🎉**

