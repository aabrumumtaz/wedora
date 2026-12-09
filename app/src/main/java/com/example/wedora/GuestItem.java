package com.example.wedora;

public class GuestItem {
    private String guestId;
    private String name;
    private String phone;
    private String guestType; // Family / Individual
    private String assignedEvent; // Mehndi / Barat / Walima / All Events
    private String rsvpStatus; // Accepted / Pending / Declined
    private long createdAt;

    public GuestItem() {
        // Firestore ke liye empty constructor zaroori hai
    }

    public GuestItem(String guestId, String name, String phone, String guestType,
                     String assignedEvent, String rsvpStatus, long createdAt) {
        this.guestId = guestId;
        this.name = name;
        this.phone = phone;
        this.guestType = guestType;
        this.assignedEvent = assignedEvent;
        this.rsvpStatus = rsvpStatus;
        this.createdAt = createdAt;
    }

    public String getGuestId() { return guestId; }
    public void setGuestId(String guestId) { this.guestId = guestId; }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public String getPhone() { return phone; }
    public void setPhone(String phone) { this.phone = phone; }

    public String getGuestType() { return guestType; }
    public void setGuestType(String guestType) { this.guestType = guestType; }

    public String getAssignedEvent() { return assignedEvent; }
    public void setAssignedEvent(String assignedEvent) { this.assignedEvent = assignedEvent; }

    public String getRsvpStatus() { return rsvpStatus; }
    public void setRsvpStatus(String rsvpStatus) { this.rsvpStatus = rsvpStatus; }

    public long getCreatedAt() { return createdAt; }
    public void setCreatedAt(long createdAt) { this.createdAt = createdAt; }
}