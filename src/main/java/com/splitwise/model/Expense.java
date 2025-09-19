package com.splitwise.model;

import javax.persistence.*;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

/**
 * Expense entity representing a shared expense
 */
@Entity
@Table(name = "expenses")
public class Expense {
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    @Column(nullable = false)
    private String description;
    
    @Column(nullable = false, precision = 10, scale = 2)
    private BigDecimal amount;
    
    @Column(nullable = false)
    private String currency;
    
    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private ExpenseCategory category;
    
    @Column
    private LocalDateTime createdAt;
    
    @Column
    private String billImagePath;
    
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "payer_id", nullable = false)
    private User payer;
    
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "group_id", nullable = false)
    private Group group;
    
    @OneToMany(mappedBy = "expense", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<ExpenseParticipant> participants = new ArrayList<>();
    
    // Constructors
    public Expense() {
        this.createdAt = LocalDateTime.now();
    }
    
    public Expense(String description, BigDecimal amount, String currency, User payer, Group group) {
        this();
        this.description = description;
        this.amount = amount;
        this.currency = currency;
        this.payer = payer;
        this.group = group;
    }
    
    // Helper methods
    public void addParticipant(User user, BigDecimal share) {
        ExpenseParticipant participant = new ExpenseParticipant(this, user, share);
        participants.add(participant);
    }
    
    public BigDecimal getTotalShare() {
        return participants.stream()
                .map(ExpenseParticipant::getShare)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
    }
    
    // Getters and Setters
    public Long getId() {
        return id;
    }
    
    public void setId(Long id) {
        this.id = id;
    }
    
    public String getDescription() {
        return description;
    }
    
    public void setDescription(String description) {
        this.description = description;
    }
    
    public BigDecimal getAmount() {
        return amount;
    }
    
    public void setAmount(BigDecimal amount) {
        this.amount = amount;
    }
    
    public String getCurrency() {
        return currency;
    }
    
    public void setCurrency(String currency) {
        this.currency = currency;
    }
    
    public ExpenseCategory getCategory() {
        return category;
    }
    
    public void setCategory(ExpenseCategory category) {
        this.category = category;
    }
    
    public LocalDateTime getCreatedAt() {
        return createdAt;
    }
    
    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }
    
    public String getBillImagePath() {
        return billImagePath;
    }
    
    public void setBillImagePath(String billImagePath) {
        this.billImagePath = billImagePath;
    }
    
    public User getPayer() {
        return payer;
    }
    
    public void setPayer(User payer) {
        this.payer = payer;
    }
    
    public Group getGroup() {
        return group;
    }
    
    public void setGroup(Group group) {
        this.group = group;
    }
    
    public List<ExpenseParticipant> getParticipants() {
        return participants;
    }
    
    public void setParticipants(List<ExpenseParticipant> participants) {
        this.participants = participants;
    }
    
    @Override
    public String toString() {
        return "Expense{" +
                "id=" + id +
                ", description='" + description + '\'' +
                ", amount=" + amount +
                ", currency='" + currency + '\'' +
                ", category=" + category +
                '}';
    }
}
