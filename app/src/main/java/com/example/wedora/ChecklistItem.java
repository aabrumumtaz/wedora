package com.example.wedora;

public class ChecklistItem {
    private String itemId;
    private String taskTitle;
    private String category;
    private long estimatedCost;
    private boolean completed;

    public ChecklistItem() {
        // Firestore ke liye empty constructor zaroori hai
    }

    public ChecklistItem(String itemId, String taskTitle, String category, long estimatedCost, boolean completed) {
        this.itemId = itemId;
        this.taskTitle = taskTitle;
        this.category = category;
        this.estimatedCost = estimatedCost;
        this.completed = completed;
    }

    public String getItemId() { return itemId; }
    public void setItemId(String itemId) { this.itemId = itemId; }

    public String getTaskTitle() { return taskTitle; }
    public void setTaskTitle(String taskTitle) { this.taskTitle = taskTitle; }

    public String getCategory() { return category; }
    public void setCategory(String category) { this.category = category; }

    public long getEstimatedCost() { return estimatedCost; }
    public void setEstimatedCost(long estimatedCost) { this.estimatedCost = estimatedCost; }

    public boolean isCompleted() { return completed; }
    public void setCompleted(boolean completed) { this.completed = completed; }
}