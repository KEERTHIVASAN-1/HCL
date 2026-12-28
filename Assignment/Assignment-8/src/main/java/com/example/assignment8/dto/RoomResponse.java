package com.example.assignment8.dto;

import com.example.assignment8.entity.Room;

public record RoomResponse(
        Long id,
        String roomNumber,
        int capacity,
        int occupied,
        int available
) {

    public static RoomResponse from(Room room) {
        return new RoomResponse(
                room.getId(),
                room.getRoomNumber(),
                room.getCapacity(),
                room.getOccupied(),
                room.getCapacity() - room.getOccupied()
        );
    }
}
