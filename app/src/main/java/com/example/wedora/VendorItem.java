package com.example.wedora;

public class VendorItem {
    private String vendorId;
    private String name;
    private String category;
    private String city;
    private String priceRange;
    private String rating;
    private String specialty;
    private String bookingStatus; // Shortlisted / Pending / Confirmed / Rejected
    private String bookedEvent;
    private String requestedDate;

    public VendorItem() {
        // Firestore ke liye empty constructor zaroori hai
    }

    public VendorItem(String vendorId, String name, String category, String city,
                      String priceRange, String rating, String specialty, String bookingStatus) {
        this.vendorId = vendorId;
        this.name = name;
        this.category = category;
        this.city = city;
        this.priceRange = priceRange;
        this.rating = rating;
        this.specialty = specialty;
        this.bookingStatus = bookingStatus;
        this.bookedEvent = "";
        this.requestedDate = "";
    }

    public String getVendorId() { return vendorId; }
    public void setVendorId(String vendorId) { this.vendorId = vendorId; }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public String getCategory() { return category; }
    public void setCategory(String category) { this.category = category; }

    public String getCity() { return city; }
    public void setCity(String city) { this.city = city; }

    public String getPriceRange() { return priceRange; }
    public void setPriceRange(String priceRange) { this.priceRange = priceRange; }

    public String getRating() { return rating; }
    public void setRating(String rating) { this.rating = rating; }

    public String getSpecialty() { return specialty; }
    public void setSpecialty(String specialty) { this.specialty = specialty; }

    public String getBookingStatus() { return bookingStatus; }
    public void setBookingStatus(String bookingStatus) { this.bookingStatus = bookingStatus; }

    public String getBookedEvent() { return bookedEvent; }
    public void setBookedEvent(String bookedEvent) { this.bookedEvent = bookedEvent; }

    public String getRequestedDate() { return requestedDate; }
    public void setRequestedDate(String requestedDate) { this.requestedDate = requestedDate; }
}