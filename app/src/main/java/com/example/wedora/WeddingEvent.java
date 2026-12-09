package com.example.wedora;

public class WeddingEvent {
    private String eventId;
    private String title;
    private String eventType;
    private String date;
    private String time;
    private String venue;
    private String dressCode;
    private String aiNotes;
    private long timestamp;

    public WeddingEvent() {
        // Firestore ke liye empty constructor zaroori hai
    }

    public WeddingEvent(String eventId, String title, String eventType, String date,
                        String time, String venue, String dressCode, String aiNotes, long timestamp) {
        this.eventId = eventId;
        this.title = title;
        this.eventType = eventType;
        this.date = date;
        this.time = time;
        this.venue = venue;
        this.dressCode = dressCode;
        this.aiNotes = aiNotes;
        this.timestamp = timestamp;
    }

    public String getEventId() { return eventId; }
    public void setEventId(String eventId) { this.eventId = eventId; }

    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }

    public String getEventType() { return eventType; }
    public void setEventType(String eventType) { this.eventType = eventType; }

    public String getDate() { return date; }
    public void setDate(String date) { this.date = date; }

    public String getTime() { return time; }
    public void setTime(String time) { this.time = time; }

    public String getVenue() { return venue; }
    public void setVenue(String venue) { this.venue = venue; }

    public String getDressCode() { return dressCode; }
    public void setDressCode(String dressCode) { this.dressCode = dressCode; }

    public String getAiNotes() { return aiNotes; }
    public void setAiNotes(String aiNotes) { this.aiNotes = aiNotes; }

    public long getTimestamp() { return timestamp; }
    public void setTimestamp(long timestamp) { this.timestamp = timestamp; }
}