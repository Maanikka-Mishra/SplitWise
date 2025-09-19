# SplitWise - Smart Expense Splitting Application 🛠️

A comprehensive Java-based expense splitting application with advanced features including OCR, multi-currency support, and smart debt simplification.

## ✨ Features

### Core Features
- **User & Group Management**: Add users and form groups for expense sharing
- **Expense Handling**: Manual expense entry with automatic OCR from bill images
- **Multi-Currency Support**: Real-time currency conversion using external APIs
- **Smart Debt Simplification**: Minimize transactions using advanced algorithms
- **Analytics & Reports**: Category-wise expenses with charts and export functionality
- **Modern JavaFX UI**: Beautiful, responsive interface with data visualization

### Advanced Features
- **OCR Integration**: Automatically extract expense details from uploaded bill images
- **Real-time Currency Conversion**: Handle expenses across different countries
- **Smart Debt Simplification**: Reduce multiple transactions to minimal settlements
- **Data Visualization**: Interactive charts and graphs for spending insights
- **Export Capabilities**: Generate reports in CSV and JSON formats

## 🚀 Quick Start

### Prerequisites
- Java 11 or later
- MySQL 8.0 or later
- Maven 3.6 or later
- Tesseract OCR (for bill image processing)

### Installation

1. **Clone the repository**
   ```bash
   git clone <repository-url>
   cd SplitWise
   ```

2. **Set up MySQL database**
   ```bash
   mysql -u root -p < database_setup.sql
   ```

3. **Install Tesseract OCR**
   - **Windows**: Download from [GitHub releases](https://github.com/UB-Mannheim/tesseract/wiki)
   - **macOS**: `brew install tesseract`
   - **Linux**: `sudo apt-get install tesseract-ocr`

4. **Configure database connection**
   - Update `src/main/resources/hibernate.cfg.xml` with your MySQL credentials
   - Or modify `DatabaseManager.java` with your connection details

5. **Build and run**
   ```bash
   mvn clean compile
   mvn javafx:run
   ```

## 🏗️ Project Structure

```
SplitWise/
├── src/main/java/com/splitwise/
│   ├── SplitWiseApplication.java          # Main application class
│   ├── controller/
│   │   └── MainController.java             # JavaFX controller
│   ├── model/
│   │   ├── User.java                      # User entity
│   │   ├── Group.java                     # Group entity
│   │   ├── Expense.java                   # Expense entity
│   │   ├── ExpenseParticipant.java        # Expense participation
│   │   ├── Balance.java                   # Balance tracking
│   │   └── ExpenseCategory.java           # Expense categories
│   ├── service/
│   │   ├── OCRService.java                # OCR functionality
│   │   ├── CurrencyService.java           # Currency conversion
│   │   └── SmartDebtService.java          # Debt simplification
│   ├── database/
│   │   └── DatabaseManager.java           # Database management
│   └── util/
│       └── ReportGenerator.java           # Report generation
├── src/main/resources/
│   ├── fxml/main.fxml                     # JavaFX UI layout
│   └── hibernate.cfg.xml                  # Database configuration
├── database_setup.sql                     # Database schema
└── pom.xml                               # Maven dependencies
```

## 🔧 Configuration

### Database Configuration
Update the database connection in `src/main/resources/hibernate.cfg.xml`:

```xml
<property name="hibernate.connection.url">jdbc:mysql://localhost:3306/splitwise</property>
<property name="hibernate.connection.username">your_username</property>
<property name="hibernate.connection.password">your_password</property>
```

### OCR Configuration
Ensure Tesseract is installed and the path is correctly set in `OCRService.java`:

```java
tesseract.setDatapath("path/to/tessdata");
```

### Currency API Configuration
The application uses the free exchangerate-api.com service. For production use, consider:
- Getting an API key for higher rate limits
- Implementing fallback APIs
- Adding caching mechanisms

## 📱 Usage

### Adding Users and Groups
1. Navigate to the "Groups" tab
2. Create a new group with name and description
3. Add members to the group

### Adding Expenses
1. Go to the "Expenses" tab
2. Fill in expense details:
   - Description
   - Amount and currency
   - Category
   - Payer
   - Participants
3. Click "Add Expense" or "Upload Bill" for OCR processing

### Smart Debt Simplification
1. Navigate to the "Analytics" tab
2. Click "Simplify Debts" to minimize transactions
3. View the simplified transaction list

### Generating Reports
1. In the "Analytics" tab
2. Click "Export Report" to generate CSV/JSON reports

## 🧪 Testing

Run the test suite:
```bash
mvn test
```

## 📊 Database Schema

The application uses the following main entities:
- **Users**: Store user information and preferences
- **Groups**: Collections of users who share expenses
- **Expenses**: Individual expense records
- **ExpenseParticipants**: Track who owes what for each expense
- **Balances**: Current balance between users

## 🔒 Security Considerations

- Database credentials should be stored securely
- API keys should be environment variables
- Input validation for all user inputs
- SQL injection prevention through Hibernate
- File upload security for OCR images

## 🚀 Deployment

### Building for Production
```bash
mvn clean package
java -jar target/splitwise-app-1.0.0.jar
```

### Docker Deployment (Optional)
Create a `Dockerfile` for containerized deployment:

```dockerfile
FROM openjdk:11-jre-slim
COPY target/splitwise-app-1.0.0.jar app.jar
EXPOSE 8080
ENTRYPOINT ["java", "-jar", "app.jar"]
```

## 🤝 Contributing

1. Fork the repository
2. Create a feature branch
3. Make your changes
4. Add tests for new functionality
5. Submit a pull request

## 📝 License

This project is licensed under the MIT License - see the LICENSE file for details.

## 🆘 Troubleshooting

### Common Issues

1. **Database Connection Failed**
   - Verify MySQL is running
   - Check connection credentials
   - Ensure database exists

2. **OCR Not Working**
   - Verify Tesseract installation
   - Check tessdata path
   - Ensure image format is supported

3. **Currency API Errors**
   - Check internet connection
   - Verify API endpoint availability
   - Check rate limits

### Getting Help

- Check the logs in the application
- Review the database setup script
- Verify all dependencies are installed
- Ensure JavaFX is properly configured

## 🎯 Future Enhancements

- [ ] Mobile app integration
- [ ] Real-time notifications
- [ ] Advanced analytics dashboard
- [ ] Machine learning for expense categorization
- [ ] Integration with banking APIs
- [ ] Multi-language support
- [ ] Cloud deployment options

---

**Built with ❤️ using Java, JavaFX, MySQL, and modern development practices.**
