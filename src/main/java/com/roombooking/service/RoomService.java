package com.roombooking.service;

import com.roombooking.dto.room.CreateRoomRequest;
import com.roombooking.dto.room.RoomResponse;
import com.roombooking.dto.room.UpdateRoomRequest;
import com.roombooking.exception.ConflictException;
import com.roombooking.exception.ResourceNotFoundException;
import com.roombooking.model.Room;
import com.roombooking.repository.RoomRepository;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Locale;

@Service
public class RoomService {
    private final RoomRepository roomRepository;

    public RoomService(RoomRepository roomRepository) { this.roomRepository = roomRepository; }

    public RoomResponse create(CreateRoomRequest request) {
        String number = request.getRoomNumber().trim().toUpperCase(Locale.ROOT);
        if (roomRepository.existsByRoomNumber(number)) {
            throw new ConflictException("Room number already exists");
        }
        Room room = new Room(request.getRoomName().trim(), number,
                request.getCapacity(), request.getDetails());
        return toResponse(roomRepository.save(room));
    }

    public List<RoomResponse> getAvailableRooms() {
        return roomRepository.findByActiveTrue().stream().map(this::toResponse).toList();
    }

    public List<RoomResponse> getAllRooms() {
        return roomRepository.findAll().stream().map(this::toResponse).toList();
    }

    public RoomResponse update(String id, UpdateRoomRequest request) {
        Room room = roomRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Room not found"));
        room.setRoomName(request.getRoomName().trim());
        room.setCapacity(request.getCapacity());
        room.setDetails(request.getDetails());
        if (request.getActive() != null) room.setActive(request.getActive());
        return toResponse(roomRepository.save(room));
    }

    public void deactivate(String id) {
        Room room = roomRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Room not found"));
        room.setActive(false);
        roomRepository.save(room);
    }

    private RoomResponse toResponse(Room r) {
        return new RoomResponse(r.getId(), r.getRoomName(), r.getRoomNumber(),
                r.getCapacity(), r.getDetails(), r.isActive());
    }
}
