package com.splitwise;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.*;

/**
 * Console-based SplitWise Application
 * No external dependencies required - uses only standard Java libraries
 */
public class ConsoleSplitWiseApplication {
    
    private List<User> users = new ArrayList<>();
    private List<Group> groups = new ArrayList<>();
    private List<Expense> expenses = new ArrayList<>();
    private Scanner scanner = new Scanner(System.in);
    
    public static void main(String[] args) {
        ConsoleSplitWiseApplication app = new ConsoleSplitWiseApplication();
        app.initializeSampleData();
        app.run();
    }
    
    private void initializeSampleData() {
        // Add sample users
        users.addAll(Arrays.asList(
            new User("John Doe", "john@example.com"),
            new User("Jane Smith", "jane@example.com"),
            new User("Bob Johnson", "bob@example.com"),
            new User("Alice Brown", "alice@example.com")
        ));
        
        // Add sample groups
        groups.addAll(Arrays.asList(
            new Group("Roommates", "Apartment expenses"),
            new Group("Trip to Europe", "Vacation expenses"),
            new Group("Office Lunch", "Team lunch expenses")
        ));
        
        // Add sample expenses
        expenses.addAll(Arrays.asList(
            new Expense("Grocery shopping", new BigDecimal("50.00"), "USD", users.get(0), groups.get(0)),
            new Expense("Electricity bill", new BigDecimal("80.00"), "USD", users.get(1), groups.get(0)),
            new Expense("Uber ride", new BigDecimal("25.50"), "USD", users.get(2), groups.get(0)),
            new Expense("Restaurant dinner", new BigDecimal("75.00"), "EUR", users.get(0), groups.get(1))
        ));
    }
    
    private void run() {
        System.out.println("=== SplitWise - Smart Expense Splitter ===");
        System.out.println("Welcome to SplitWise! Choose an option:");
        
        while (true) {
            displayMainMenu();
            int choice = getIntInput("Enter your choice (1-8): ");
            
            switch (choice) {
                case 1:
                    showDashboard();
                    break;
                case 2:
                    addExpense();
                    break;
                case 3:
                    showExpenses();
                    break;
                case 4:
                    addUser();
                    break;
                case 5:
                    showUsers();
                    break;
                case 6:
                    addGroup();
                    break;
                case 7:
                    showGroups();
                    break;
                case 8:
                    showAnalytics();
                    break;
                case 9:
                    System.out.println("Thank you for using SplitWise! Goodbye!");
                    return;
                default:
                    System.out.println("Invalid choice. Please try again.");
            }
            
            System.out.println("\nPress Enter to continue...");
            scanner.nextLine();
        }
    }
    
    private void displayMainMenu() {
        System.out.println("\n" + "=".repeat(50));
        System.out.println("SPLITWISE MAIN MENU");
        System.out.println("=".repeat(50));
        System.out.println("1. Dashboard");
        System.out.println("2. Add Expense");
        System.out.println("3. View Expenses");
        System.out.println("4. Add User");
        System.out.println("5. View Users");
        System.out.println("6. Add Group");
        System.out.println("7. View Groups");
        System.out.println("8. Analytics");
        System.out.println("9. Exit");
        System.out.println("=".repeat(50));
    }
    
    private void showDashboard() {
        System.out.println("\n" + "=".repeat(50));
        System.out.println("DASHBOARD");
        System.out.println("=".repeat(50));
        
        BigDecimal totalExpenses = calculateTotalExpenses();
        BigDecimal averageExpense = calculateAverageExpense();
        
        System.out.printf("Total Expenses: $%.2f%n", totalExpenses);
        System.out.printf("Average Expense: $%.2f%n", averageExpense);
        System.out.printf("Total Users: %d%n", users.size());
        System.out.printf("Total Groups: %d%n", groups.size());
        System.out.printf("Total Expenses Count: %d%n", expenses.size());
        
        System.out.println("\nRecent Expenses:");
        System.out.println("-".repeat(80));
        System.out.printf("%-20s %-15s %-10s %-15s %-15s%n", 
            "Description", "Amount", "Currency", "Payer", "Group");
        System.out.println("-".repeat(80));
        
        List<Expense> recentExpenses = expenses.stream()
            .sorted((e1, e2) -> e2.getDate().compareTo(e1.getDate()))
            .limit(5)
            .toList();
            
        for (Expense expense : recentExpenses) {
            System.out.printf("%-20s $%-14.2f %-10s %-15s %-15s%n",
                expense.getDescription(),
                expense.getAmount(),
                expense.getCurrency(),
                expense.getPayer().getName(),
                expense.getGroup().getName());
        }
    }
    
    private void addExpense() {
        System.out.println("\n" + "=".repeat(50));
        System.out.println("ADD NEW EXPENSE");
        System.out.println("=".repeat(50));
        
        String description = getStringInput("Enter expense description: ");
        BigDecimal amount = getBigDecimalInput("Enter amount: ");
        String currency = getStringInput("Enter currency (USD, EUR, GBP, INR): ");
        
        System.out.println("\nAvailable users:");
        for (int i = 0; i < users.size(); i++) {
            System.out.printf("%d. %s (%s)%n", i + 1, users.get(i).getName(), users.get(i).getEmail());
        }
        
        int payerIndex = getIntInput("Select payer (1-" + users.size() + "): ") - 1;
        if (payerIndex < 0 || payerIndex >= users.size()) {
            System.out.println("Invalid user selection.");
            return;
        }
        
        System.out.println("\nAvailable groups:");
        for (int i = 0; i < groups.size(); i++) {
            System.out.printf("%d. %s - %s%n", i + 1, groups.get(i).getName(), groups.get(i).getDescription());
        }
        
        int groupIndex = getIntInput("Select group (1-" + groups.size() + "): ") - 1;
        if (groupIndex < 0 || groupIndex >= groups.size()) {
            System.out.println("Invalid group selection.");
            return;
        }
        
        Expense expense = new Expense(description, amount, currency, users.get(payerIndex), groups.get(groupIndex));
        expenses.add(expense);
        
        System.out.println("\nExpense added successfully!");
        System.out.printf("Description: %s%n", expense.getDescription());
        System.out.printf("Amount: $%.2f %s%n", expense.getAmount(), expense.getCurrency());
        System.out.printf("Payer: %s%n", expense.getPayer().getName());
        System.out.printf("Group: %s%n", expense.getGroup().getName());
    }
    
    private void showExpenses() {
        System.out.println("\n" + "=".repeat(50));
        System.out.println("ALL EXPENSES");
        System.out.println("=".repeat(50));
        
        if (expenses.isEmpty()) {
            System.out.println("No expenses found.");
            return;
        }
        
        System.out.printf("%-20s %-15s %-10s %-15s %-15s %-20s%n", 
            "Description", "Amount", "Currency", "Payer", "Group", "Date");
        System.out.println("-".repeat(100));
        
        for (Expense expense : expenses) {
            System.out.printf("%-20s $%-14.2f %-10s %-15s %-15s %-20s%n",
                expense.getDescription(),
                expense.getAmount(),
                expense.getCurrency(),
                expense.getPayer().getName(),
                expense.getGroup().getName(),
                expense.getFormattedDate());
        }
    }
    
    private void addUser() {
        System.out.println("\n" + "=".repeat(50));
        System.out.println("ADD NEW USER");
        System.out.println("=".repeat(50));
        
        String name = getStringInput("Enter user name: ");
        String email = getStringInput("Enter email: ");
        
        User user = new User(name, email);
        users.add(user);
        
        System.out.println("\nUser added successfully!");
        System.out.printf("Name: %s%n", user.getName());
        System.out.printf("Email: %s%n", user.getEmail());
    }
    
    private void showUsers() {
        System.out.println("\n" + "=".repeat(50));
        System.out.println("ALL USERS");
        System.out.println("=".repeat(50));
        
        if (users.isEmpty()) {
            System.out.println("No users found.");
            return;
        }
        
        System.out.printf("%-20s %-30s%n", "Name", "Email");
        System.out.println("-".repeat(50));
        
        for (User user : users) {
            System.out.printf("%-20s %-30s%n", user.getName(), user.getEmail());
        }
    }
    
    private void addGroup() {
        System.out.println("\n" + "=".repeat(50));
        System.out.println("ADD NEW GROUP");
        System.out.println("=".repeat(50));
        
        String name = getStringInput("Enter group name: ");
        String description = getStringInput("Enter group description: ");
        
        Group group = new Group(name, description);
        groups.add(group);
        
        System.out.println("\nGroup added successfully!");
        System.out.printf("Name: %s%n", group.getName());
        System.out.printf("Description: %s%n", group.getDescription());
    }
    
    private void showGroups() {
        System.out.println("\n" + "=".repeat(50));
        System.out.println("ALL GROUPS");
        System.out.println("=".repeat(50));
        
        if (groups.isEmpty()) {
            System.out.println("No groups found.");
            return;
        }
        
        System.out.printf("%-20s %-40s%n", "Name", "Description");
        System.out.println("-".repeat(60));
        
        for (Group group : groups) {
            System.out.printf("%-20s %-40s%n", group.getName(), group.getDescription());
        }
    }
    
    private void showAnalytics() {
        System.out.println("\n" + "=".repeat(50));
        System.out.println("ANALYTICS");
        System.out.println("=".repeat(50));
        
        BigDecimal totalExpenses = calculateTotalExpenses();
        BigDecimal averageExpense = calculateAverageExpense();
        
        System.out.printf("Total Expenses: $%.2f%n", totalExpenses);
        System.out.printf("Average Expense: $%.2f%n", averageExpense);
        System.out.printf("Total Users: %d%n", users.size());
        System.out.printf("Total Groups: %d%n", groups.size());
        System.out.printf("Total Expenses Count: %d%n", expenses.size());
        
        // Currency breakdown
        Map<String, BigDecimal> currencyTotals = new HashMap<>();
        for (Expense expense : expenses) {
            currencyTotals.merge(expense.getCurrency(), expense.getAmount(), BigDecimal::add);
        }
        
        System.out.println("\nExpenses by Currency:");
        System.out.println("-".repeat(30));
        for (Map.Entry<String, BigDecimal> entry : currencyTotals.entrySet()) {
            System.out.printf("%-10s: $%.2f%n", entry.getKey(), entry.getValue());
        }
        
        // Top payers
        Map<String, BigDecimal> payerTotals = new HashMap<>();
        for (Expense expense : expenses) {
            payerTotals.merge(expense.getPayer().getName(), expense.getAmount(), BigDecimal::add);
        }
        
        System.out.println("\nTop Payers:");
        System.out.println("-".repeat(30));
        payerTotals.entrySet().stream()
            .sorted((e1, e2) -> e2.getValue().compareTo(e1.getValue()))
            .limit(5)
            .forEach(entry -> System.out.printf("%-20s: $%.2f%n", entry.getKey(), entry.getValue()));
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
    
    private String getStringInput(String prompt) {
        System.out.print(prompt);
        return scanner.nextLine();
    }
    
    private int getIntInput(String prompt) {
        while (true) {
            try {
                System.out.print(prompt);
                return Integer.parseInt(scanner.nextLine());
            } catch (NumberFormatException e) {
                System.out.println("Invalid input. Please enter a number.");
            }
        }
    }
    
    private BigDecimal getBigDecimalInput(String prompt) {
        while (true) {
            try {
                System.out.print(prompt);
                return new BigDecimal(scanner.nextLine());
            } catch (NumberFormatException e) {
                System.out.println("Invalid input. Please enter a valid number.");
            }
        }
    }
    
    // Data classes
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
        
        public Group(String name, String description) {
            this.name = name;
            this.description = description;
        }
        
        public String getName() { return name; }
        public String getDescription() { return description; }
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
        public LocalDateTime getDate() { return date; }
        public String getFormattedDate() { 
            return date.format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm")); 
        }
    }
}

