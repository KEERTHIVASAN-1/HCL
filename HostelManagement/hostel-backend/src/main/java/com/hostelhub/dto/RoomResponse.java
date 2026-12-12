package com.hostelhub.dto;

import com.hostelhub.entity.Room;

public record RoomResponse(
        Long id,
        String roomNumber,
        String block,
        Long hostelBlockId,
        Integer floor,
        String roomType,
        Integer capacity,
        long occupied,
        long availableSeats
) {

    public static RoomResponse from(Room room, long occupied) {
        return new RoomResponse(
                room.getId(),
                room.getRoomNumber(),
                room.getHostelBlock().getCode(),
                room.getHostelBlock().getId(),
                room.getFloor(),
                room.getRoomType(),
                room.getCapacity(),
                occupied,
                room.getCapacity() - occupied
        );
    }
}
