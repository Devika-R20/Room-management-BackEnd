package com.roombooking.dto.booking;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;

public class BookingResponse {
    private final String id;
    private final String roomId;
    private final String roomName;
    private final  String roomNumber;
    private final String userEmail;
    private final LocalDate bookingDate;
    private final  LocalTime startTime;
    private final LocalTime endTime;
    private final String status;
    private final LocalDateTime createdAt;

    public BookingResponse(String id, String roomId, String roomName, String roomNumber,
                           String userEmail, LocalDate bookingDate, LocalTime startTime,
                           LocalTime endTime, String status, LocalDateTime createdAt) {
        this.id = id; this.roomId = roomId; this.roomName = roomName;
        this.roomNumber = roomNumber; this.userEmail = userEmail;
        this.bookingDate = bookingDate; this.startTime = startTime;
        this.endTime = endTime; this.status = status; this.createdAt = createdAt;
    }
    public String getId() { return id; }
    public String getRoomId() { return roomId; }
    public String getRoomName() { return roomName; }
    public String getRoomNumber() { return roomNumber; }
    public String getUserEmail() { return userEmail; }
    public LocalDate getBookingDate() { return bookingDate; }
    public LocalTime getStartTime() { return startTime; }
    public LocalTime getEndTime() { return endTime; }
    public String getStatus() { return status; }
    public LocalDateTime getCreatedAt() { return createdAt; }
}
