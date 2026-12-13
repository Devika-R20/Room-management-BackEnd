package com.roombooking.model;

import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

@Document(collection = "rooms")
public class Room {
    @Id
    private String id;
    private String roomName;
    private String roomNumber;
    private int capacity;
    private String details;
    private boolean active = true;

    public Room() {}

    public Room(String roomName, String roomNumber, int capacity, String details) {
        this.roomName = roomName;
        this.roomNumber = roomNumber;
        this.capacity = capacity;
        this.details = details;
        this.active = true;
    }

    public String getId() { return id; }
    public void setId(String id) { this.id = id; }
    public String getRoomName() { return roomName; }
    public void setRoomName(String roomName) { this.roomName = roomName; }
    public String getRoomNumber() { return roomNumber; }
    public void setRoomNumber(String roomNumber) { this.roomNumber = roomNumber; }
    public int getCapacity() { return capacity; }
    public void setCapacity(int capacity) { this.capacity = capacity; }
    public String getDetails() { return details; }
    public void setDetails(String details) { this.details = details; }
    public boolean isActive() { return active; }
    public void setActive(boolean active) { this.active = active; }
}
