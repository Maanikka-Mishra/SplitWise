package com.splitwise.model;

import javax.persistence.*;
import java.math.BigDecimal;

/**
 * Entity representing a user's participation in an expense
 */
@Entity
@Table(name = "expense_participants")
public class ExpenseParticipant {
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "expense_id", nullable = false)
    private Expense expense;
    
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", nullable = false)
    private User user;
    
    @Column(nullable = false, precision = 10, scale = 2)
    private BigDecimal share;
    
    @Column(nullable = false)
    private Boolean isPaid = false;
    
    // Constructors
    public ExpenseParticipant() {}
    
    public ExpenseParticipant(Expense expense, User user, BigDecimal share) {
        this.expense = expense;
        this.user = user;
        this.share = share;
    }
    
    // Getters and Setters
    public Long getId() {
        return id;
    }
    
    public void setId(Long id) {
        this.id = id;
    }
    
    public Expense getExpense() {
        return expense;
    }
    
    public void setExpense(Expense expense) {
        this.expense = expense;
    }
    
    public User getUser() {
        return user;
    }
    
    public void setUser(User user) {
        this.user = user;
    }
    
    public BigDecimal getShare() {
        return share;
    }
    
    public void setShare(BigDecimal share) {
        this.share = share;
    }
    
    public Boolean getIsPaid() {
        return isPaid;
    }
    
    public void setIsPaid(Boolean isPaid) {
        this.isPaid = isPaid;
    }
    
    @Override
    public String toString() {
        return "ExpenseParticipant{" +
                "id=" + id +
                ", user=" + (user != null ? user.getName() : "null") +
                ", share=" + share +
                ", isPaid=" + isPaid +
                '}';
    }
}
