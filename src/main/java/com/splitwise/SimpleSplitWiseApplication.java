package com.splitwise;

import javafx.application.Application;
import javafx.application.Platform;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.layout.*;
import javafx.scene.paint.Color;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;
import javafx.stage.Stage;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;

/**
 * Simple SplitWise Application without external dependencies
 * Uses only JavaFX and standard Java libraries
 */
public class SimpleSplitWiseApplication extends Application {
    
    private Stage primaryStage;
    private ObservableList<Expense> expenses = FXCollections.observableArrayList();
    private ObservableList<User> users = FXCollections.observableArrayList();
    private ObservableList<Group> groups = FXCollections.observableArrayList();
    
    @Override
    public void start(Stage primaryStage) {
        this.primaryStage = primaryStage;
        
        // Initialize sample data
        initializeSampleData();
        
        // Create main scene
        Scene scene = createMainScene();
        
        primaryStage.setTitle("SplitWise - Simple Expense Splitter");
        primaryStage.setScene(scene);
        primaryStage.setMinWidth(1000);
        primaryStage.setMinHeight(700);
        primaryStage.show();
    }
    
    private void initializeSampleData() {
        // Add sample users
        users.addAll(
            new User("John Doe", "john@example.com"),
            new User("Jane Smith", "jane@example.com"),
            new User("Bob Johnson", "bob@example.com"),
            new User("Alice Brown", "alice@example.com")
        );
        
        // Add sample groups
        groups.addAll(
            new Group("Roommates", "Apartment expenses"),
            new Group("Trip to Europe", "Vacation expenses"),
            new Group("Office Lunch", "Team lunch expenses")
        );
        
        // Add sample expenses
        expenses.addAll(
            new Expense("Grocery shopping", new BigDecimal("50.00"), "USD", users.get(0), groups.get(0)),
            new Expense("Electricity bill", new BigDecimal("80.00"), "USD", users.get(1), groups.get(0)),
            new Expense("Uber ride", new BigDecimal("25.50"), "USD", users.get(2), groups.get(0)),
            new Expense("Restaurant dinner", new BigDecimal("75.00"), "EUR", users.get(0), groups.get(1))
        );
    }
    
    private Scene createMainScene() {
        TabPane tabPane = new TabPane();
        
        // Dashboard Tab
        Tab dashboardTab = createDashboardTab();
        tabPane.getTabs().add(dashboardTab);
        
        // Expenses Tab
        Tab expensesTab = createExpensesTab();
        tabPane.getTabs().add(expensesTab);
        
        // Groups Tab
        Tab groupsTab = createGroupsTab();
        tabPane.getTabs().add(groupsTab);
        
        // Analytics Tab
        Tab analyticsTab = createAnalyticsTab();
        tabPane.getTabs().add(analyticsTab);
        
        return new Scene(tabPane, 1200, 800);
    }
    
    private Tab createDashboardTab() {
        Tab tab = new Tab("Dashboard");
        
        VBox mainContent = new VBox(20);
        mainContent.setPadding(new Insets(20));
        
        // Header
        Label titleLabel = new Label("SplitWise Dashboard");
        titleLabel.setFont(Font.font("Arial", FontWeight.BOLD, 24));
        titleLabel.setTextFill(Color.DARKBLUE);
        
        // Stats cards
        HBox statsBox = new HBox(20);
        statsBox.setAlignment(Pos.CENTER);
        
        VBox totalExpensesCard = createStatsCard("Total Expenses", "$" + calculateTotalExpenses().toString(), Color.LIGHTBLUE);
        VBox totalUsersCard = createStatsCard("Total Users", String.valueOf(users.size()), Color.LIGHTGREEN);
        VBox totalGroupsCard = createStatsCard("Total Groups", String.valueOf(groups.size()), Color.LIGHTCORAL);
        
        statsBox.getChildren().addAll(totalExpensesCard, totalUsersCard, totalGroupsCard);
        
        // Recent expenses
        Label recentLabel = new Label("Recent Expenses");
        recentLabel.setFont(Font.font("Arial", FontWeight.BOLD, 16));
        
        TableView<Expense> recentTable = new TableView<>();
        recentTable.setItems(expenses);
        recentTable.setMaxHeight(200);
        
        TableColumn<Expense, String> descCol = new TableColumn<>("Description");
        descCol.setCellValueFactory(new PropertyValueFactory<>("description"));
        
        TableColumn<Expense, BigDecimal> amountCol = new TableColumn<>("Amount");
        amountCol.setCellValueFactory(new PropertyValueFactory<>("amount"));
        
        TableColumn<Expense, String> currencyCol = new TableColumn<>("Currency");
        currencyCol.setCellValueFactory(new PropertyValueFactory<>("currency"));
        
        recentTable.getColumns().addAll(descCol, amountCol, currencyCol);
        
        mainContent.getChildren().addAll(titleLabel, statsBox, recentLabel, recentTable);
        
        tab.setContent(mainContent);
        return tab;
    }
    
    private Tab createExpensesTab() {
        Tab tab = new Tab("Expenses");
        
        VBox mainContent = new VBox(20);
        mainContent.setPadding(new Insets(20));
        
        // Add expense form
        VBox formBox = new VBox(10);
        formBox.setStyle("-fx-background-color: #f0f0f0; -fx-padding: 15; -fx-background-radius: 5;");
        
        Label formTitle = new Label("Add New Expense");
        formTitle.setFont(Font.font("Arial", FontWeight.BOLD, 16));
        
        HBox formRow1 = new HBox(10);
        formRow1.getChildren().addAll(
            new Label("Description:"), new TextField(),
            new Label("Amount:"), new TextField(),
            new Label("Currency:"), new ComboBox<>(FXCollections.observableArrayList("USD", "EUR", "GBP", "INR"))
        );
        
        HBox formRow2 = new HBox(10);
        formRow2.getChildren().addAll(
            new Label("Payer:"), new ComboBox<>(users),
            new Label("Group:"), new ComboBox<>(groups),
            new Button("Add Expense")
        );
        
        formBox.getChildren().addAll(formTitle, formRow1, formRow2);
        
        // Expenses table
        TableView<Expense> expensesTable = new TableView<>();
        expensesTable.setItems(expenses);
        
        TableColumn<Expense, String> descriptionCol = new TableColumn<>("Description");
        descriptionCol.setCellValueFactory(new PropertyValueFactory<>("description"));
        descriptionCol.setPrefWidth(200);
        
        TableColumn<Expense, BigDecimal> amountCol = new TableColumn<>("Amount");
        amountCol.setCellValueFactory(new PropertyValueFactory<>("amount"));
        amountCol.setPrefWidth(100);
        
        TableColumn<Expense, String> currencyCol = new TableColumn<>("Currency");
        currencyCol.setCellValueFactory(new PropertyValueFactory<>("currency"));
        currencyCol.setPrefWidth(80);
        
        TableColumn<Expense, String> payerCol = new TableColumn<>("Payer");
        payerCol.setCellValueFactory(new PropertyValueFactory<>("payerName"));
        payerCol.setPrefWidth(120);
        
        TableColumn<Expense, String> groupCol = new TableColumn<>("Group");
        groupCol.setCellValueFactory(new PropertyValueFactory<>("groupName"));
        groupCol.setPrefWidth(120);
        
        TableColumn<Expense, String> dateCol = new TableColumn<>("Date");
        dateCol.setCellValueFactory(new PropertyValueFactory<>("formattedDate"));
        dateCol.setPrefWidth(150);
        
        expensesTable.getColumns().addAll(descriptionCol, amountCol, currencyCol, payerCol, groupCol, dateCol);
        
        mainContent.getChildren().addAll(formBox, expensesTable);
        
        tab.setContent(mainContent);
        return tab;
    }
    
    private Tab createGroupsTab() {
        Tab tab = new Tab("Groups");
        
        VBox mainContent = new VBox(20);
        mainContent.setPadding(new Insets(20));
        
        // Add group form
        VBox formBox = new VBox(10);
        formBox.setStyle("-fx-background-color: #f0f0f0; -fx-padding: 15; -fx-background-radius: 5;");
        
        Label formTitle = new Label("Create New Group");
        formTitle.setFont(Font.font("Arial", FontWeight.BOLD, 16));
        
        HBox formRow = new HBox(10);
        formRow.getChildren().addAll(
            new Label("Group Name:"), new TextField(),
            new Label("Description:"), new TextField(),
            new Button("Create Group")
        );
        
        formBox.getChildren().addAll(formTitle, formRow);
        
        // Groups table
        TableView<Group> groupsTable = new TableView<>();
        groupsTable.setItems(groups);
        
        TableColumn<Group, String> nameCol = new TableColumn<>("Name");
        nameCol.setCellValueFactory(new PropertyValueFactory<>("name"));
        nameCol.setPrefWidth(200);
        
        TableColumn<Group, String> descCol = new TableColumn<>("Description");
        descCol.setCellValueFactory(new PropertyValueFactory<>("description"));
        descCol.setPrefWidth(300);
        
        TableColumn<Group, Integer> memberCol = new TableColumn<>("Members");
        memberCol.setCellValueFactory(new PropertyValueFactory<>("memberCount"));
        memberCol.setPrefWidth(100);
        
        groupsTable.getColumns().addAll(nameCol, descCol, memberCol);
        
        mainContent.getChildren().addAll(formBox, groupsTable);
        
        tab.setContent(mainContent);
        return tab;
    }
    
    private Tab createAnalyticsTab() {
        Tab tab = new Tab("Analytics");
        
        VBox mainContent = new VBox(20);
        mainContent.setPadding(new Insets(20));
        
        Label titleLabel = new Label("Expense Analytics");
        titleLabel.setFont(Font.font("Arial", FontWeight.BOLD, 20));
        
        // Summary stats
        VBox summaryBox = new VBox(10);
        summaryBox.setStyle("-fx-background-color: #e8f4fd; -fx-padding: 15; -fx-background-radius: 5;");
        
        Label summaryTitle = new Label("Summary");
        summaryTitle.setFont(Font.font("Arial", FontWeight.BOLD, 16));
        
        Label totalExpensesLabel = new Label("Total Expenses: $" + calculateTotalExpenses());
        Label averageExpenseLabel = new Label("Average Expense: $" + calculateAverageExpense());
        Label totalUsersLabel = new Label("Total Users: " + users.size());
        Label totalGroupsLabel = new Label("Total Groups: " + groups.size());
        
        summaryBox.getChildren().addAll(summaryTitle, totalExpensesLabel, averageExpenseLabel, totalUsersLabel, totalGroupsLabel);
        
        // Export buttons
        HBox buttonBox = new HBox(10);
        Button exportCSVButton = new Button("Export to CSV");
        Button exportJSONButton = new Button("Export to JSON");
        Button simplifyDebtsButton = new Button("Simplify Debts");
        
        buttonBox.getChildren().addAll(exportCSVButton, exportJSONButton, simplifyDebtsButton);
        
        mainContent.getChildren().addAll(titleLabel, summaryBox, buttonBox);
        
        tab.setContent(mainContent);
        return tab;
    }
    
    private VBox createStatsCard(String title, String value, Color color) {
        VBox card = new VBox(5);
        card.setAlignment(Pos.CENTER);
        card.setPadding(new Insets(15));
        card.setStyle("-fx-background-color: " + color.toString().replace("0x", "#") + "; -fx-background-radius: 5;");
        card.setMinWidth(150);
        
        Label titleLabel = new Label(title);
        titleLabel.setFont(Font.font("Arial", FontWeight.BOLD, 12));
        
        Label valueLabel = new Label(value);
        valueLabel.setFont(Font.font("Arial", FontWeight.BOLD, 18));
        valueLabel.setTextFill(Color.DARKBLUE);
        
        card.getChildren().addAll(titleLabel, valueLabel);
        return card;
    }
    
    private BigDecimal calculateTotalExpenses() {
        return expenses.stream()
                .map(Expense::getAmount)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
    }
    
    private BigDecimal calculateAverageExpense() {
        if (expenses.isEmpty()) {
            return BigDecimal.ZERO;
        }
        return calculateTotalExpenses().divide(new BigDecimal(expenses.size()), 2, BigDecimal.ROUND_HALF_UP);
    }
    
    public static void main(String[] args) {
        launch(args);
    }
    
    // Simple data classes
    public static class User {
        private String name;
        private String email;
        
        public User(String name, String email) {
            this.name = name;
            this.email = email;
        }
        
        public String getName() { return name; }
        public String getEmail() { return email; }
        
        @Override
        public String toString() {
            return name;
        }
    }
    
    public static class Group {
        private String name;
        private String description;
        private int memberCount;
        
        public Group(String name, String description) {
            this.name = name;
            this.description = description;
            this.memberCount = 0;
        }
        
        public String getName() { return name; }
        public String getDescription() { return description; }
        public int getMemberCount() { return memberCount; }
    }
    
    public static class Expense {
        private String description;
        private BigDecimal amount;
        private String currency;
        private User payer;
        private Group group;
        private LocalDateTime date;
        
        public Expense(String description, BigDecimal amount, String currency, User payer, Group group) {
            this.description = description;
            this.amount = amount;
            this.currency = currency;
            this.payer = payer;
            this.group = group;
            this.date = LocalDateTime.now();
        }
        
        public String getDescription() { return description; }
        public BigDecimal getAmount() { return amount; }
        public String getCurrency() { return currency; }
        public User getPayer() { return payer; }
        public Group getGroup() { return group; }
        public String getPayerName() { return payer.getName(); }
        public String getGroupName() { return group.getName(); }
        public String getFormattedDate() { 
            return date.format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm")); 
        }
    }
}

