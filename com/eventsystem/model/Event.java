package com.eventsystem.model;

import java.io.Serializable;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

public class Event implements Serializable {
    private static final long serialVersionUID = 1L;
    private String id;
    private String name;
    private String address;
    private Category category;
    private LocalDateTime dateTime;
    private String description;
    private List<String> participants;

    public Event(String id, String name, String address, Category category, LocalDateTime dateTime, String description) {
        this.id = id;
        this.name = name;
        this.address = address;
        this.category = category;
        this.dateTime = dateTime;
        this.description = description;
        this.participants = new ArrayList<>();
    }

    public String getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public String getAddress() {
        return address;
    }

    public Category getCategory() {
        return category;
    }

    public LocalDateTime getDateTime() {
        return dateTime;
    }

    public String getDescription() {
        return description;
    }

    public List<String> getParticipants() {
        return participants;
    }

    public void setName(String name) {
        this.name = name;
    }

    public void setAddress(String address) {
        this.address = address;
    }

    public void setCategory(Category category) {
        this.category = category;
    }

    public void setDateTime(LocalDateTime dateTime) {
        this.dateTime = dateTime;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public void addParticipant(String userId) {
        if (!this.participants.contains(userId)) {
            this.participants.add(userId);
        }
    }

    public void removeParticipant(String userId) {
        this.participants.remove(userId);
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        Event event = (Event) o;
        return Objects.equals(id, event.id);
    }

    @Override
    public int hashCode() {
        return Objects.hash(id);
    }

    @Override
    public String toString() {
        return "Event{" +
               "id=\'" + id + "\', " +
               "name=\'" + name + "\', " +
               "address=\'" + address + "\', " +
               "category=" + category +
               ", dateTime=" + dateTime +
               ", description=\'" + description + "\', " +
               "participants=" + participants +
               "}";
    }
}