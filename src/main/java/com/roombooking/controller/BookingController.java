package com.roombooking.controller;

import com.roombooking.dto.booking.BookingResponse;
import com.roombooking.dto.booking.CreateBookingRequest;
import com.roombooking.model.User;
import com.roombooking.service.BookingService;
import jakarta.validation.Valid;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@SecurityRequirement(name = "bearerAuth")
@RestController
@RequestMapping("/api/bookings")
@PreAuthorize("hasRole('USER')")
public class BookingController {
    private final BookingService bookingService;
    public BookingController(BookingService bookingService) { this.bookingService = bookingService; }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public BookingResponse create(@Valid @RequestBody CreateBookingRequest request,
                                  @AuthenticationPrincipal User currentUser) {
        return bookingService.create(request, currentUser);
    }

    @GetMapping("/my")
    public List<BookingResponse> getMyBookings(@AuthenticationPrincipal User currentUser) {
        return bookingService.getMyBookings(currentUser);
    }

    @GetMapping("/{id}")
    public BookingResponse getMyBooking(@PathVariable String id,
                                        @AuthenticationPrincipal User currentUser) {
        return bookingService.getMyBooking(id, currentUser);
    }

    @PatchMapping("/{id}/cancel")
    public BookingResponse cancel(@PathVariable String id,
                                  @AuthenticationPrincipal User currentUser) {
        return bookingService.cancelMyBooking(id, currentUser);
    }
}
