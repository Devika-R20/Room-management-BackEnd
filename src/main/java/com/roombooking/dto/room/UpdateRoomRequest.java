package com.roombooking.dto.room;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;

public class UpdateRoomRequest {
    @NotBlank private String roomName;
    @Min(1) private int capacity;
    private String details;
    private Boolean active;

    public String getRoomName() { return roomName; }
    public void setRoomName(String roomName) { this.roomName = roomName; }
    public int getCapacity() { return capacity; }
    public void setCapacity(int capacity) { this.capacity = capacity; }
    public String getDetails() { return details; }
    public void setDetails(String details) { this.details = details; }
    public Boolean getActive() { return active; }
    public void setActive(Boolean active) { this.active = active; }
}
