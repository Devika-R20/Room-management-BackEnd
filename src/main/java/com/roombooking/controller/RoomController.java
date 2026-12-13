package com.roombooking.controller;

import com.roombooking.dto.room.RoomResponse;
import com.roombooking.service.RoomService;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@SecurityRequirement(name = "bearerAuth")
@RestController
@RequestMapping("/api/rooms")
public class RoomController {
    private final RoomService roomService;
    public RoomController(RoomService roomService) { this.roomService = roomService; }

    @GetMapping
    public List<RoomResponse> getAvailableRooms() {
        return roomService.getAvailableRooms();
    }
}
