package com.splitwise.util;

import com.splitwise.model.Expense;
import com.splitwise.model.ExpenseCategory;
import com.splitwise.model.Group;
import com.splitwise.model.User;
import com.splitwise.service.SmartDebtService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.FileWriter;
import java.io.IOException;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * Utility class for generating reports in various formats
 */
public class ReportGenerator {
    
    private static final Logger logger = LoggerFactory.getLogger(ReportGenerator.class);
    
    /**
     * Generate CSV report for expenses
     */
    public static void generateExpenseCSV(List<Expense> expenses, String filePath) throws IOException {
        logger.info("Generating expense CSV report to: {}", filePath);
        
        try (FileWriter writer = new FileWriter(filePath)) {
            // Write header
            writer.append("Date,Description,Amount,Currency,Category,Payer,Group\n");
            
            // Write data
            for (Expense expense : expenses) {
                writer.append(expense.getCreatedAt().format(DateTimeFormatter.ISO_LOCAL_DATE))
                      .append(",")
                      .append(escapeCSV(expense.getDescription()))
                      .append(",")
                      .append(expense.getAmount().toString())
                      .append(",")
                      .append(expense.getCurrency())
                      .append(",")
                      .append(expense.getCategory().getDisplayName())
                      .append(",")
                      .append(expense.getPayer().getName())
                      .append(",")
                      .append(expense.getGroup().getName())
                      .append("\n");
            }
        }
        
        logger.info("CSV report generated successfully");
    }
    
    /**
     * Generate JSON report for expenses
     */
    public static void generateExpenseJSON(List<Expense> expenses, String filePath) throws IOException {
        logger.info("Generating expense JSON report to: {}", filePath);
        
        try (FileWriter writer = new FileWriter(filePath)) {
            writer.append("{\n");
            writer.append("  \"reportGenerated\": \"").append(LocalDateTime.now().toString()).append("\",\n");
            writer.append("  \"totalExpenses\": ").append(String.valueOf(expenses.size())).append(",\n");
            writer.append("  \"expenses\": [\n");
            
            for (int i = 0; i < expenses.size(); i++) {
                Expense expense = expenses.get(i);
                writer.append("    {\n");
                writer.append("      \"id\": ").append(String.valueOf(expense.getId())).append(",\n");
                writer.append("      \"description\": \"").append(escapeJSON(expense.getDescription())).append("\",\n");
                writer.append("      \"amount\": ").append(expense.getAmount().toString()).append(",\n");
                writer.append("      \"currency\": \"").append(expense.getCurrency()).append("\",\n");
                writer.append("      \"category\": \"").append(expense.getCategory().getDisplayName()).append("\",\n");
                writer.append("      \"payer\": \"").append(expense.getPayer().getName()).append("\",\n");
                writer.append("      \"group\": \"").append(expense.getGroup().getName()).append("\",\n");
                writer.append("      \"date\": \"").append(expense.getCreatedAt().toString()).append("\"\n");
                writer.append("    }");
                
                if (i < expenses.size() - 1) {
                    writer.append(",");
                }
                writer.append("\n");
            }
            
            writer.append("  ]\n");
            writer.append("}\n");
        }
        
        logger.info("JSON report generated successfully");
    }
    
    /**
     * Generate summary report with analytics
     */
    public static void generateSummaryReport(List<Expense> expenses, List<SmartDebtService.Transaction> transactions, String filePath) throws IOException {
        logger.info("Generating summary report to: {}", filePath);
        
        try (FileWriter writer = new FileWriter(filePath)) {
            writer.append("SplitWise Summary Report\n");
            writer.append("Generated: ").append(LocalDateTime.now().format(DateTimeFormatter.ISO_LOCAL_DATE_TIME)).append("\n\n");
            
            // Total expenses
            BigDecimal totalAmount = expenses.stream()
                    .map(Expense::getAmount)
                    .reduce(BigDecimal.ZERO, BigDecimal::add);
            writer.append("Total Expenses: $").append(totalAmount.toString()).append("\n");
            writer.append("Number of Expenses: ").append(String.valueOf(expenses.size())).append("\n\n");
            
            // Category breakdown
            writer.append("Expenses by Category:\n");
            Map<ExpenseCategory, BigDecimal> categoryTotals = expenses.stream()
                    .collect(Collectors.groupingBy(
                            Expense::getCategory,
                            Collectors.reducing(BigDecimal.ZERO, Expense::getAmount, BigDecimal::add)
                    ));
            
            for (Map.Entry<ExpenseCategory, BigDecimal> entry : categoryTotals.entrySet()) {
                writer.append("  ").append(entry.getKey().getDisplayName())
                      .append(": $").append(entry.getValue().toString()).append("\n");
            }
            
            writer.append("\n");
            
            // Debt simplification
            writer.append("Debt Simplification:\n");
            writer.append("  Original transactions: ").append(String.valueOf(expenses.size())).append("\n");
            writer.append("  Simplified transactions: ").append(String.valueOf(transactions.size())).append("\n");
            writer.append("  Transactions saved: ").append(String.valueOf(expenses.size() - transactions.size())).append("\n\n");
            
            // Simplified transactions
            writer.append("Simplified Transactions:\n");
            for (SmartDebtService.Transaction transaction : transactions) {
                writer.append("  ").append(transaction.toString()).append("\n");
            }
        }
        
        logger.info("Summary report generated successfully");
    }
    
    /**
     * Generate category-wise analytics
     */
    public static Map<ExpenseCategory, BigDecimal> getCategoryAnalytics(List<Expense> expenses) {
        return expenses.stream()
                .collect(Collectors.groupingBy(
                        Expense::getCategory,
                        Collectors.reducing(BigDecimal.ZERO, Expense::getAmount, BigDecimal::add)
                ));
    }
    
    /**
     * Generate user-wise analytics
     */
    public static Map<User, BigDecimal> getUserAnalytics(List<Expense> expenses) {
        return expenses.stream()
                .collect(Collectors.groupingBy(
                        Expense::getPayer,
                        Collectors.reducing(BigDecimal.ZERO, Expense::getAmount, BigDecimal::add)
                ));
    }
    
    /**
     * Generate monthly analytics
     */
    public static Map<String, BigDecimal> getMonthlyAnalytics(List<Expense> expenses) {
        return expenses.stream()
                .collect(Collectors.groupingBy(
                        expense -> expense.getCreatedAt().format(DateTimeFormatter.ofPattern("yyyy-MM")),
                        Collectors.reducing(BigDecimal.ZERO, Expense::getAmount, BigDecimal::add)
                ));
    }
    
    /**
     * Escape CSV field
     */
    private static String escapeCSV(String field) {
        if (field == null) return "";
        if (field.contains(",") || field.contains("\"") || field.contains("\n")) {
            return "\"" + field.replace("\"", "\"\"") + "\"";
        }
        return field;
    }
    
    /**
     * Escape JSON string
     */
    private static String escapeJSON(String str) {
        if (str == null) return "";
        return str.replace("\"", "\\\"")
                  .replace("\n", "\\n")
                  .replace("\r", "\\r")
                  .replace("\t", "\\t");
    }
}
