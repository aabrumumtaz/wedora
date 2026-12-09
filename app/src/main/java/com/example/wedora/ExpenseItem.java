package com.example.wedora;

public class ExpenseItem {
    private String expenseId;
    private String title;
    private long amount;
    private String category;
    private String eventName;
    private String dateStr;
    private long createdAt;

    public ExpenseItem() {
        // Firestore ke liye empty constructor zaroori hai
    }

    public ExpenseItem(String expenseId, String title, long amount, String category,
                       String eventName, String dateStr, long createdAt) {
        this.expenseId = expenseId;
        this.title = title;
        this.amount = amount;
        this.category = category;
        this.eventName = eventName;
        this.dateStr = dateStr;
        this.createdAt = createdAt;
    }

    public String getExpenseId() { return expenseId; }
    public void setExpenseId(String expenseId) { this.expenseId = expenseId; }

    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }

    public long getAmount() { return amount; }
    public void setAmount(long amount) { this.amount = amount; }

    public String getCategory() { return category; }
    public void setCategory(String category) { this.category = category; }

    public String getEventName() { return eventName; }
    public void setEventName(String eventName) { this.eventName = eventName; }

    public String getDateStr() { return dateStr; }
    public void setDateStr(String dateStr) { this.dateStr = dateStr; }

    public long getCreatedAt() { return createdAt; }
    public void setCreatedAt(long createdAt) { this.createdAt = createdAt; }
}