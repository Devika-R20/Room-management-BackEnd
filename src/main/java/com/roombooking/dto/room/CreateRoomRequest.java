package com.roombooking.dto.room;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;

public class CreateRoomRequest {
    @NotBlank private String roomName;
    @NotBlank private String roomNumber;
    @Min(1) private int capacity;
    private String details;

    public String getRoomName() { return roomName; }
    public void setRoomName(String roomName) { this.roomName = roomName; }
    public String getRoomNumber() { return roomNumber; }
    public void setRoomNumber(String roomNumber) { this.roomNumber = roomNumber; }
    public int getCapacity() { return capacity; }
    public void setCapacity(int capacity) { this.capacity = capacity; }
    public String getDetails() { return details; }
    public void setDetails(String details) { this.details = details; }
}
