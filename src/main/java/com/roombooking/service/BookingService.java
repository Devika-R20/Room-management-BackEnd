package com.roombooking.service;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.ZoneId;
import java.util.List;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import com.roombooking.dto.booking.BookingResponse;
import com.roombooking.dto.booking.CreateBookingRequest;
import com.roombooking.exception.ConflictException;
import com.roombooking.exception.ResourceNotFoundException;
import com.roombooking.model.Booking;
import com.roombooking.model.Room;
import com.roombooking.model.User;
import com.roombooking.model.enums.BookingStatus;
import com.roombooking.repository.BookingRepository;
import com.roombooking.repository.RoomRepository;

@Service
public class BookingService {
    private final BookingRepository bookingRepository;
    private final RoomRepository roomRepository;

    @Value("${app.timezone:Asia/Kolkata}")
    private String timezone;

    public BookingService(BookingRepository bookingRepository, RoomRepository roomRepository) {
        this.bookingRepository = bookingRepository;
        this.roomRepository = roomRepository;
    }

    private ZoneId zoneId() {
        return ZoneId.of(timezone);
    }

    public BookingResponse create(CreateBookingRequest request, User currentUser) {
        if (!request.getEndTime().isAfter(request.getStartTime())) {
            throw new IllegalArgumentException("End time must be later than start time");
        }
        if (request.getBookingDate().isBefore(LocalDate.now(zoneId()))) {
            throw new IllegalArgumentException("Booking date cannot be in the past");
        }
        if (request.getBookingDate().isEqual(LocalDate.now(zoneId()))
                && !request.getStartTime().isAfter(LocalTime.now(zoneId()))) {
            throw new IllegalArgumentException("Booking start time must be in the future");
        }

        Room room = roomRepository.findById(request.getRoomId())
                .orElseThrow(() -> new ResourceNotFoundException("Room not found"));
        if (!room.isActive()) {
            throw new ConflictException("This room is currently unavailable");
        }

        List<Booking> overlaps = bookingRepository.findOverlappingBookings(
                room.getId(), request.getBookingDate(), request.getStartTime(), request.getEndTime());
        if (!overlaps.isEmpty()) {
            throw new ConflictException("This room is already booked for an overlapping time slot");
        }

        Booking booking = new Booking();
        booking.setRoomId(room.getId());
        booking.setRoomName(room.getRoomName());
        booking.setRoomNumber(room.getRoomNumber());
        booking.setUserId(currentUser.getId());
        booking.setUserEmail(currentUser.getEmail());
        booking.setBookingDate(request.getBookingDate());
        booking.setStartTime(request.getStartTime());
        booking.setEndTime(request.getEndTime());
        booking.setStatus(BookingStatus.CONFIRMED);
        booking.setCreatedAt(LocalDateTime.now());

        return toResponse(bookingRepository.save(booking));
    }

    public List<BookingResponse> getMyBookings(User currentUser) {
        return bookingRepository.findByUserIdOrderByCreatedAtDesc(currentUser.getId())
                .stream().map(this::toResponse).toList();
    }

    public List<BookingResponse> getAllBookings() {
        return bookingRepository.findAllByOrderByCreatedAtDesc()
                .stream().map(this::toResponse).toList();
    }

    public BookingResponse getMyBooking(String id, User currentUser) {
        Booking booking = bookingRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Booking not found"));
        if (!booking.getUserId().equals(currentUser.getId())) {
            throw new ResourceNotFoundException("Booking not found");
        }
        return toResponse(booking);
    }

    public BookingResponse cancelMyBooking(String id, User currentUser) {
        Booking booking = bookingRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Booking not found"));
        if (!booking.getUserId().equals(currentUser.getId())) {
            throw new ResourceNotFoundException("Booking not found");
        }
        if (booking.getStatus() == BookingStatus.CANCELLED) {
            throw new ConflictException("Booking is already cancelled");
        }
        booking.setStatus(BookingStatus.CANCELLED);
        return toResponse(bookingRepository.save(booking));
    }

    private BookingResponse toResponse(Booking b) {
        return new BookingResponse(b.getId(), b.getRoomId(), b.getRoomName(),
                b.getRoomNumber(), b.getUserEmail(), b.getBookingDate(), b.getStartTime(),
                b.getEndTime(), b.getStatus().name(), b.getCreatedAt());
    }
}
