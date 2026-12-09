package com.example.wedora;

public class AiAdviceNote {
    private String noteId;
    private String promptTopic;
    private String adviceText;
    private long createdAt;

    public AiAdviceNote() {
        // Firestore ke liye empty constructor zaroori hai
    }

    public AiAdviceNote(String noteId, String promptTopic, String adviceText, long createdAt) {
        this.noteId = noteId;
        this.promptTopic = promptTopic;
        this.adviceText = adviceText;
        this.createdAt = createdAt;
    }

    public String getNoteId() { return noteId; }
    public void setNoteId(String noteId) { this.noteId = noteId; }

    public String getPromptTopic() { return promptTopic; }
    public void setPromptTopic(String promptTopic) { this.promptTopic = promptTopic; }

    public String getAdviceText() { return adviceText; }
    public void setAdviceText(String adviceText) { this.adviceText = adviceText; }

    public long getCreatedAt() { return createdAt; }
    public void setCreatedAt(long createdAt) { this.createdAt = createdAt; }
}