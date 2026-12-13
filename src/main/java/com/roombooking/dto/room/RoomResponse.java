package com.roombooking.dto.room;

public class RoomResponse {
    private String id;
    private String roomName;
    private String roomNumber;
    private int capacity;
    private String details;
    private boolean active;

    public RoomResponse(String id, String roomName, String roomNumber, int capacity,
                        String details, boolean active) {
        this.id = id; this.roomName = roomName; this.roomNumber = roomNumber;
        this.capacity = capacity; this.details = details; this.active = active;
    }
    public String getId() { return id; }
    public String getRoomName() { return roomName; }
    public String getRoomNumber() { return roomNumber; }
    public int getCapacity() { return capacity; }
    public String getDetails() { return details; }
    public boolean isActive() { return active; }
}
