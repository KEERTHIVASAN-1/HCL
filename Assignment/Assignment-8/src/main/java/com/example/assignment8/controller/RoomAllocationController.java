package com.example.assignment8.controller;

import com.example.assignment8.dto.AllocationRequest;
import com.example.assignment8.dto.RoomRequest;
import com.example.assignment8.dto.RoomResponse;
import com.example.assignment8.service.RoomAllocationService;
import jakarta.validation.Valid;
import java.net.URI;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/rooms")
public class RoomAllocationController {

    private final RoomAllocationService roomAllocationService;

    public RoomAllocationController(RoomAllocationService roomAllocationService) {
        this.roomAllocationService = roomAllocationService;
    }

    @PostMapping
    public ResponseEntity<RoomResponse> createRoom(@Valid @RequestBody RoomRequest request) {
        RoomResponse response = RoomResponse.from(
                roomAllocationService.createRoom(request.roomNumber(), request.capacity())
        );
        return ResponseEntity.created(URI.create("/api/rooms/" + response.id()))
                .body(response);
    }

    @GetMapping("/{roomId}")
    public RoomResponse getRoom(@PathVariable Long roomId) {
        return RoomResponse.from(roomAllocationService.getById(roomId));
    }

    @PostMapping("/{roomId}/allocations")
    public RoomResponse allocate(
            @PathVariable Long roomId,
            @Valid @RequestBody AllocationRequest request
    ) {
        return RoomResponse.from(
                roomAllocationService.allocate(roomId, request.beds())
        );
    }
}
