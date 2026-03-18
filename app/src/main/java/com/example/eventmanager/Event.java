package com.example.eventmanager;

public class Event {
    private int id;
    private String title;
    private String description;
    private String poster;
    private String eventDate;
    private String registrationClosingDate;
    private int maxSeats;

    public Event() {}

    public Event(int id, String title, String description, String poster, String eventDate, String registrationClosingDate, int maxSeats) {
        this.id = id;
        this.title = title;
        this.description = description;
        this.poster = poster;
        this.eventDate = eventDate;
        this.registrationClosingDate = registrationClosingDate;
        this.maxSeats = maxSeats;
    }

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }
    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }
    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }
    public String getPoster() { return poster; }
    public void setPoster(String poster) { this.poster = poster; }
    public String getEventDate() { return eventDate; }
    public void setEventDate(String eventDate) { this.eventDate = eventDate; }
    public String getRegistrationClosingDate() { return registrationClosingDate; }
    public void setRegistrationClosingDate(String registrationClosingDate) { this.registrationClosingDate = registrationClosingDate; }
    public int getMaxSeats() { return maxSeats; }
    public void setMaxSeats(int maxSeats) { this.maxSeats = maxSeats; }
    
    @Override
    public String toString() {
        return title;
    }
}
