package com.splitwise.service;

import com.splitwise.model.Balance;
import com.splitwise.model.User;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.math.BigDecimal;
import java.util.*;

/**
 * Service for smart debt simplification
 * Reduces multiple transactions into minimal settlements
 */
public class SmartDebtService {
    
    private static final Logger logger = LoggerFactory.getLogger(SmartDebtService.class);
    
    /**
     * Simplify debts for a group by minimizing the number of transactions
     */
    public List<Transaction> simplifyDebts(List<Balance> balances) {
        logger.info("Simplifying debts for {} balances", balances.size());
        
        // Create a map of user -> net balance
        Map<User, BigDecimal> netBalances = calculateNetBalances(balances);
        
        // Separate creditors and debtors
        List<DebtNode> creditors = new ArrayList<>();
        List<DebtNode> debtors = new ArrayList<>();
        
        for (Map.Entry<User, BigDecimal> entry : netBalances.entrySet()) {
            BigDecimal amount = entry.getValue();
            if (amount.compareTo(BigDecimal.ZERO) > 0) {
                creditors.add(new DebtNode(entry.getKey(), amount));
            } else if (amount.compareTo(BigDecimal.ZERO) < 0) {
                debtors.add(new DebtNode(entry.getKey(), amount.abs()));
            }
        }
        
        // Sort by amount (largest first)
        creditors.sort((a, b) -> b.amount.compareTo(a.amount));
        debtors.sort((a, b) -> b.amount.compareTo(a.amount));
        
        // Generate minimal transactions
        List<Transaction> transactions = generateMinimalTransactions(creditors, debtors);
        
        logger.info("Simplified {} balances into {} transactions", balances.size(), transactions.size());
        return transactions;
    }
    
    /**
     * Calculate net balance for each user
     */
    private Map<User, BigDecimal> calculateNetBalances(List<Balance> balances) {
        Map<User, BigDecimal> netBalances = new HashMap<>();
        
        for (Balance balance : balances) {
            User user = balance.getUser();
            BigDecimal amount = balance.getAmount();
            
            netBalances.merge(user, amount, BigDecimal::add);
        }
        
        return netBalances;
    }
    
    /**
     * Generate minimal transactions using greedy algorithm
     */
    private List<Transaction> generateMinimalTransactions(List<DebtNode> creditors, List<DebtNode> debtors) {
        List<Transaction> transactions = new ArrayList<>();
        
        int creditorIndex = 0;
        int debtorIndex = 0;
        
        while (creditorIndex < creditors.size() && debtorIndex < debtors.size()) {
            DebtNode creditor = creditors.get(creditorIndex);
            DebtNode debtor = debtors.get(debtorIndex);
            
            BigDecimal transactionAmount = creditor.amount.min(debtor.amount);
            
            if (transactionAmount.compareTo(BigDecimal.ZERO) > 0) {
                transactions.add(new Transaction(
                    debtor.user, 
                    creditor.user, 
                    transactionAmount
                ));
                
                // Update amounts
                creditor.amount = creditor.amount.subtract(transactionAmount);
                debtor.amount = debtor.amount.subtract(transactionAmount);
                
                // Move to next if current is settled
                if (creditor.amount.compareTo(BigDecimal.ZERO) == 0) {
                    creditorIndex++;
                }
                if (debtor.amount.compareTo(BigDecimal.ZERO) == 0) {
                    debtorIndex++;
                }
            } else {
                break;
            }
        }
        
        return transactions;
    }
    
    /**
     * Alternative algorithm using graph theory approach
     */
    public List<Transaction> simplifyDebtsGraph(List<Balance> balances) {
        logger.info("Simplifying debts using graph theory approach");
        
        Map<User, BigDecimal> netBalances = calculateNetBalances(balances);
        
        // Create positive and negative balance lists
        List<DebtNode> positiveBalances = new ArrayList<>();
        List<DebtNode> negativeBalances = new ArrayList<>();
        
        for (Map.Entry<User, BigDecimal> entry : netBalances.entrySet()) {
            BigDecimal amount = entry.getValue();
            if (amount.compareTo(BigDecimal.ZERO) > 0) {
                positiveBalances.add(new DebtNode(entry.getKey(), amount));
            } else if (amount.compareTo(BigDecimal.ZERO) < 0) {
                negativeBalances.add(new DebtNode(entry.getKey(), amount.abs()));
            }
        }
        
        // Use recursive approach to find optimal solution
        List<Transaction> transactions = new ArrayList<>();
        findOptimalTransactions(positiveBalances, negativeBalances, transactions);
        
        logger.info("Graph approach generated {} transactions", transactions.size());
        return transactions;
    }
    
    /**
     * Recursive method to find optimal transactions
     */
    private void findOptimalTransactions(List<DebtNode> creditors, List<DebtNode> debtors, List<Transaction> transactions) {
        if (creditors.isEmpty() || debtors.isEmpty()) {
            return;
        }
        
        // Find the best match (creditor with highest amount, debtor with highest amount)
        DebtNode bestCreditor = creditors.get(0);
        DebtNode bestDebtor = debtors.get(0);
        
        BigDecimal transactionAmount = bestCreditor.amount.min(bestDebtor.amount);
        
        if (transactionAmount.compareTo(BigDecimal.ZERO) > 0) {
            transactions.add(new Transaction(
                bestDebtor.user,
                bestCreditor.user,
                transactionAmount
            ));
            
            // Update amounts
            bestCreditor.amount = bestCreditor.amount.subtract(transactionAmount);
            bestDebtor.amount = bestDebtor.amount.subtract(transactionAmount);
            
            // Remove settled nodes
            creditors.removeIf(node -> node.amount.compareTo(BigDecimal.ZERO) == 0);
            debtors.removeIf(node -> node.amount.compareTo(BigDecimal.ZERO) == 0);
            
            // Recursive call
            findOptimalTransactions(creditors, debtors, transactions);
        }
    }
    
    /**
     * Calculate total number of transactions needed without simplification
     */
    public int calculateOriginalTransactionCount(List<Balance> balances) {
        return balances.size();
    }
    
    /**
     * Calculate savings from debt simplification
     */
    public int calculateSavings(List<Balance> balances, List<Transaction> simplifiedTransactions) {
        int originalCount = calculateOriginalTransactionCount(balances);
        int simplifiedCount = simplifiedTransactions.size();
        return originalCount - simplifiedCount;
    }
    
    /**
     * Inner class representing a debt node
     */
    private static class DebtNode {
        User user;
        BigDecimal amount;
        
        DebtNode(User user, BigDecimal amount) {
            this.user = user;
            this.amount = amount;
        }
    }
    
    /**
     * Inner class representing a simplified transaction
     */
    public static class Transaction {
        private User debtor;
        private User creditor;
        private BigDecimal amount;
        
        public Transaction(User debtor, User creditor, BigDecimal amount) {
            this.debtor = debtor;
            this.creditor = creditor;
            this.amount = amount;
        }
        
        // Getters
        public User getDebtor() {
            return debtor;
        }
        
        public User getCreditor() {
            return creditor;
        }
        
        public BigDecimal getAmount() {
            return amount;
        }
        
        @Override
        public String toString() {
            return String.format("%s owes %s $%.2f", debtor.getName(), creditor.getName(), amount);
        }
    }
}
