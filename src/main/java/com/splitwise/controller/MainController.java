package com.splitwise.controller;

import com.splitwise.model.*;
import com.splitwise.service.*;
import javafx.application.Platform;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.stage.FileChooser;
import javafx.stage.Stage;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.File;
import java.math.BigDecimal;
import java.net.URL;
import java.time.LocalDateTime;
import java.util.List;
import java.util.ResourceBundle;
import java.util.concurrent.CompletableFuture;

/**
 * Main controller for the SplitWise application
 */
public class MainController implements Initializable {
    
    private static final Logger logger = LoggerFactory.getLogger(MainController.class);
    
    // Services
    private final CurrencyService currencyService = new CurrencyService();
    private final OCRService ocrService = new OCRService();
    private final SmartDebtService smartDebtService = new SmartDebtService();
    
    // UI Components
    @FXML private TabPane mainTabPane;
    @FXML private Tab dashboardTab;
    @FXML private Tab expensesTab;
    @FXML private Tab groupsTab;
    @FXML private Tab analyticsTab;
    
    // Dashboard components
    @FXML private Label totalExpensesLabel;
    @FXML private Label totalBalancesLabel;
    @FXML private Label currencyLabel;
    @FXML private PieChart categoryChart;
    @FXML private BarChart<String, Number> monthlyChart;
    
    // Expenses components
    @FXML private TableView<Expense> expensesTable;
    @FXML private TableColumn<Expense, String> descriptionColumn;
    @FXML private TableColumn<Expense, BigDecimal> amountColumn;
    @FXML private TableColumn<Expense, String> currencyColumn;
    @FXML private TableColumn<Expense, ExpenseCategory> categoryColumn;
    @FXML private TableColumn<Expense, LocalDateTime> dateColumn;
    
    @FXML private TextField descriptionField;
    @FXML private TextField amountField;
    @FXML private ComboBox<String> currencyComboBox;
    @FXML private ComboBox<ExpenseCategory> categoryComboBox;
    @FXML private ComboBox<User> payerComboBox;
    @FXML private ListView<User> participantsListView;
    @FXML private Button addExpenseButton;
    @FXML private Button uploadBillButton;
    
    // Groups components
    @FXML private TableView<Group> groupsTable;
    @FXML private TableColumn<Group, String> groupNameColumn;
    @FXML private TableColumn<Group, String> descriptionColumn;
    @FXML private TableColumn<Group, Integer> memberCountColumn;
    
    @FXML private TextField groupNameField;
    @FXML private TextArea groupDescriptionField;
    @FXML private Button createGroupButton;
    @FXML private Button addMemberButton;
    
    // Analytics components
    @FXML private TableView<SmartDebtService.Transaction> transactionsTable;
    @FXML private TableColumn<SmartDebtService.Transaction, String> debtorColumn;
    @FXML private TableColumn<SmartDebtService.Transaction, String> creditorColumn;
    @FXML private TableColumn<SmartDebtService.Transaction, BigDecimal> transactionAmountColumn;
    
    @FXML private Button simplifyDebtsButton;
    @FXML private Button exportReportButton;
    
    // Data
    private ObservableList<Expense> expenses = FXCollections.observableArrayList();
    private ObservableList<Group> groups = FXCollections.observableArrayList();
    private ObservableList<User> users = FXCollections.observableArrayList();
    private ObservableList<SmartDebtService.Transaction> transactions = FXCollections.observableArrayList();
    
    private Stage primaryStage;
    
    @Override
    public void initialize(URL location, ResourceBundle resources) {
        logger.info("Initializing MainController");
        
        setupTables();
        setupComboBoxes();
        setupEventHandlers();
        loadInitialData();
    }
    
    public void setPrimaryStage(Stage primaryStage) {
        this.primaryStage = primaryStage;
    }
    
    private void setupTables() {
        // Expenses table
        descriptionColumn.setCellValueFactory(new PropertyValueFactory<>("description"));
        amountColumn.setCellValueFactory(new PropertyValueFactory<>("amount"));
        currencyColumn.setCellValueFactory(new PropertyValueFactory<>("currency"));
        categoryColumn.setCellValueFactory(new PropertyValueFactory<>("category"));
        dateColumn.setCellValueFactory(new PropertyValueFactory<>("createdAt"));
        
        expensesTable.setItems(expenses);
        
        // Groups table
        groupNameColumn.setCellValueFactory(new PropertyValueFactory<>("name"));
        descriptionColumn.setCellValueFactory(new PropertyValueFactory<>("description"));
        memberCountColumn.setCellValueFactory(new PropertyValueFactory<>("members"));
        
        groupsTable.setItems(groups);
        
        // Transactions table
        debtorColumn.setCellValueFactory(new PropertyValueFactory<>("debtor"));
        creditorColumn.setCellValueFactory(new PropertyValueFactory<>("creditor"));
        transactionAmountColumn.setCellValueFactory(new PropertyValueFactory<>("amount"));
        
        transactionsTable.setItems(transactions);
    }
    
    private void setupComboBoxes() {
        // Currency combo box
        currencyComboBox.getItems().addAll("USD", "EUR", "GBP", "INR", "JPY", "CAD", "AUD");
        currencyComboBox.setValue("USD");
        
        // Category combo box
        categoryComboBox.getItems().addAll(ExpenseCategory.values());
        categoryComboBox.setValue(ExpenseCategory.OTHER);
        
        // Payer combo box
        payerComboBox.setItems(users);
        
        // Participants list view
        participantsListView.setItems(users);
        participantsListView.getSelectionModel().setSelectionMode(SelectionMode.MULTIPLE);
    }
    
    private void setupEventHandlers() {
        addExpenseButton.setOnAction(e -> addExpense());
        uploadBillButton.setOnAction(e -> uploadBill());
        createGroupButton.setOnAction(e -> createGroup());
        addMemberButton.setOnAction(e -> addMemberToGroup());
        simplifyDebtsButton.setOnAction(e -> simplifyDebts());
        exportReportButton.setOnAction(e -> exportReport());
    }
    
    private void loadInitialData() {
        // Load sample data for demonstration
        loadSampleUsers();
        loadSampleGroups();
        loadSampleExpenses();
        updateDashboard();
    }
    
    private void loadSampleUsers() {
        users.addAll(
            new User("john@example.com", "John Doe"),
            new User("jane@example.com", "Jane Smith"),
            new User("bob@example.com", "Bob Johnson"),
            new User("alice@example.com", "Alice Brown")
        );
    }
    
    private void loadSampleGroups() {
        Group group1 = new Group("Roommates", "Apartment expenses");
        Group group2 = new Group("Trip to Europe", "Vacation expenses");
        
        groups.addAll(group1, group2);
    }
    
    private void loadSampleExpenses() {
        if (!users.isEmpty() && !groups.isEmpty()) {
            User payer = users.get(0);
            Group group = groups.get(0);
            
            Expense expense1 = new Expense("Groceries", new BigDecimal("50.00"), "USD", payer, group);
            expense1.setCategory(ExpenseCategory.FOOD);
            
            Expense expense2 = new Expense("Uber ride", new BigDecimal("15.50"), "USD", payer, group);
            expense2.setCategory(ExpenseCategory.TRANSPORT);
            
            expenses.addAll(expense1, expense2);
        }
    }
    
    private void addExpense() {
        try {
            String description = descriptionField.getText();
            BigDecimal amount = new BigDecimal(amountField.getText());
            String currency = currencyComboBox.getValue();
            ExpenseCategory category = categoryComboBox.getValue();
            User payer = payerComboBox.getValue();
            
            if (description.isEmpty() || payer == null) {
                showAlert("Error", "Please fill in all required fields");
                return;
            }
            
            Group selectedGroup = groupsTable.getSelectionModel().getSelectedItem();
            if (selectedGroup == null) {
                showAlert("Error", "Please select a group");
                return;
            }
            
            Expense expense = new Expense(description, amount, currency, payer, selectedGroup);
            expense.setCategory(category);
            
            // Add participants
            List<User> selectedParticipants = participantsListView.getSelectionModel().getSelectedItems();
            for (User participant : selectedParticipants) {
                BigDecimal share = amount.divide(new BigDecimal(selectedParticipants.size()), 2, BigDecimal.ROUND_HALF_UP);
                expense.addParticipant(participant, share);
            }
            
            expenses.add(expense);
            
            // Clear form
            descriptionField.clear();
            amountField.clear();
            
            updateDashboard();
            showAlert("Success", "Expense added successfully");
            
        } catch (Exception e) {
            logger.error("Error adding expense", e);
            showAlert("Error", "Failed to add expense: " + e.getMessage());
        }
    }
    
    private void uploadBill() {
        FileChooser fileChooser = new FileChooser();
        fileChooser.setTitle("Select Bill Image");
        fileChooser.getExtensionFilters().addAll(
            new FileChooser.ExtensionFilter("Image Files", "*.png", "*.jpg", "*.jpeg", "*.gif", "*.bmp")
        );
        
        File selectedFile = fileChooser.showOpenDialog(primaryStage);
        if (selectedFile != null) {
            processBillImage(selectedFile);
        }
    }
    
    private void processBillImage(File imageFile) {
        CompletableFuture.runAsync(() -> {
            try {
                OCRService.ExpenseInfo expenseInfo = ocrService.processBillImage(imageFile);
                
                Platform.runLater(() -> {
                    // Auto-fill form with extracted data
                    descriptionField.setText(expenseInfo.getDescription());
                    amountField.setText(expenseInfo.getAmount().toString());
                    currencyComboBox.setValue(expenseInfo.getCurrency());
                    
                    showAlert("OCR Success", "Bill processed successfully!\n" +
                        "Amount: " + expenseInfo.getAmount() + " " + expenseInfo.getCurrency() + "\n" +
                        "Description: " + expenseInfo.getDescription());
                });
                
            } catch (Exception e) {
                Platform.runLater(() -> {
                    logger.error("Error processing bill image", e);
                    showAlert("OCR Error", "Failed to process bill image: " + e.getMessage());
                });
            }
        });
    }
    
    private void createGroup() {
        String name = groupNameField.getText();
        String description = groupDescriptionField.getText();
        
        if (name.isEmpty()) {
            showAlert("Error", "Please enter a group name");
            return;
        }
        
        Group group = new Group(name, description);
        groups.add(group);
        
        groupNameField.clear();
        groupDescriptionField.clear();
        
        showAlert("Success", "Group created successfully");
    }
    
    private void addMemberToGroup() {
        Group selectedGroup = groupsTable.getSelectionModel().getSelectedItem();
        User selectedUser = users.get(0); // For demo purposes
        
        if (selectedGroup != null && selectedUser != null) {
            selectedGroup.addMember(selectedUser);
            groupsTable.refresh();
            showAlert("Success", "Member added to group");
        }
    }
    
    private void simplifyDebts() {
        // This would typically load balances from database
        // For demo purposes, we'll create some sample balances
        List<Balance> sampleBalances = createSampleBalances();
        
        List<SmartDebtService.Transaction> simplifiedTransactions = smartDebtService.simplifyDebts(sampleBalances);
        transactions.clear();
        transactions.addAll(simplifiedTransactions);
        
        int savings = smartDebtService.calculateSavings(sampleBalances, simplifiedTransactions);
        showAlert("Debt Simplification", 
            "Simplified " + sampleBalances.size() + " balances into " + simplifiedTransactions.size() + " transactions.\n" +
            "Saved " + savings + " transactions!");
    }
    
    private List<Balance> createSampleBalances() {
        // Create sample balances for demonstration
        List<Balance> balances = new ArrayList<>();
        
        if (!users.isEmpty() && !groups.isEmpty()) {
            User user1 = users.get(0);
            User user2 = users.get(1);
            Group group = groups.get(0);
            
            balances.add(new Balance(user1, group, new BigDecimal("50.00"), "USD"));
            balances.add(new Balance(user2, group, new BigDecimal("-30.00"), "USD"));
        }
        
        return balances;
    }
    
    private void exportReport() {
        // Implementation for exporting reports
        showAlert("Export", "Report export functionality would be implemented here");
    }
    
    private void updateDashboard() {
        // Calculate total expenses
        BigDecimal totalExpenses = expenses.stream()
            .map(Expense::getAmount)
            .reduce(BigDecimal.ZERO, BigDecimal::add);
        
        totalExpensesLabel.setText("$" + totalExpenses.toString());
        totalBalancesLabel.setText(String.valueOf(expenses.size()));
        
        // Update charts (simplified for demo)
        updateCategoryChart();
    }
    
    private void updateCategoryChart() {
        // Implementation for updating category pie chart
        // This would analyze expenses by category and update the chart
    }
    
    private void showAlert(String title, String message) {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }
}
