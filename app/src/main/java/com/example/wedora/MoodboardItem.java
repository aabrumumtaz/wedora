package com.example.wedora;

public class MoodboardItem {
    private String itemId;
    private String title;
    private String category;
    private String notes;
    private String imageUri;
    private long createdAt;

    public MoodboardItem() {
        // Firestore ke liye empty constructor zaroori hai
    }

    public MoodboardItem(String itemId, String title, String category, String notes, String imageUri, long createdAt) {
        this.itemId = itemId;
        this.title = title;
        this.category = category;
        this.notes = notes;
        this.imageUri = imageUri;
        this.createdAt = createdAt;
    }

    public String getItemId() { return itemId; }
    public void setItemId(String itemId) { this.itemId = itemId; }

    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }

    public String getCategory() { return category; }
    public void setCategory(String category) { this.category = category; }

    public String getNotes() { return notes; }
    public void setNotes(String notes) { this.notes = notes; }

    public String getImageUri() { return imageUri; }
    public void setImageUri(String imageUri) { this.imageUri = imageUri; }

    public long getCreatedAt() { return createdAt; }
    public void setCreatedAt(long createdAt) { this.createdAt = createdAt; }
}