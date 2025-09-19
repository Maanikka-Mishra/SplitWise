package com.splitwise.model;

/**
 * Enumeration for expense categories
 */
public enum ExpenseCategory {
    FOOD("Food & Dining"),
    TRANSPORT("Transportation"),
    ENTERTAINMENT("Entertainment"),
    UTILITIES("Utilities"),
    SHOPPING("Shopping"),
    HEALTHCARE("Healthcare"),
    TRAVEL("Travel"),
    EDUCATION("Education"),
    RENT("Rent & Housing"),
    OTHER("Other");
    
    private final String displayName;
    
    ExpenseCategory(String displayName) {
        this.displayName = displayName;
    }
    
    public String getDisplayName() {
        return displayName;
    }
    
    @Override
    public String toString() {
        return displayName;
    }
}
