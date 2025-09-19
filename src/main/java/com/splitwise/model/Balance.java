package com.splitwise.model;

import javax.persistence.*;
import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * Balance entity representing the amount one user owes another
 */
@Entity
@Table(name = "balances")
public class Balance {
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", nullable = false)
    private User user;
    
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "group_id", nullable = false)
    private Group group;
    
    @Column(nullable = false, precision = 10, scale = 2)
    private BigDecimal amount;
    
    @Column(nullable = false)
    private String currency;
    
    @Column
    private LocalDateTime lastUpdated;
    
    @Column
    private Boolean isSettled = false;
    
    // Constructors
    public Balance() {
        this.lastUpdated = LocalDateTime.now();
    }
    
    public Balance(User user, Group group, BigDecimal amount, String currency) {
        this();
        this.user = user;
        this.group = group;
        this.amount = amount;
        this.currency = currency;
    }
    
    // Helper methods
    public void addAmount(BigDecimal amount) {
        this.amount = this.amount.add(amount);
        this.lastUpdated = LocalDateTime.now();
    }
    
    public void subtractAmount(BigDecimal amount) {
        this.amount = this.amount.subtract(amount);
        this.lastUpdated = LocalDateTime.now();
    }
    
    public boolean isDebt() {
        return amount.compareTo(BigDecimal.ZERO) > 0;
    }
    
    public boolean isCredit() {
        return amount.compareTo(BigDecimal.ZERO) < 0;
    }
    
    // Getters and Setters
    public Long getId() {
        return id;
    }
    
    public void setId(Long id) {
        this.id = id;
    }
    
    public User getUser() {
        return user;
    }
    
    public void setUser(User user) {
        this.user = user;
    }
    
    public Group getGroup() {
        return group;
    }
    
    public void setGroup(Group group) {
        this.group = group;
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
    
    public LocalDateTime getLastUpdated() {
        return lastUpdated;
    }
    
    public void setLastUpdated(LocalDateTime lastUpdated) {
        this.lastUpdated = lastUpdated;
    }
    
    public Boolean getIsSettled() {
        return isSettled;
    }
    
    public void setIsSettled(Boolean isSettled) {
        this.isSettled = isSettled;
    }
    
    @Override
    public String toString() {
        return "Balance{" +
                "id=" + id +
                ", user=" + (user != null ? user.getName() : "null") +
                ", amount=" + amount +
                ", currency='" + currency + '\'' +
                ", isSettled=" + isSettled +
                '}';
    }
}
