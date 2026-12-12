package com.hostelhub.dto;

import com.hostelhub.entity.Room;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record RoomRequest(
        @NotBlank @Size(max = 20) String roomNumber,
        @NotNull @Min(0) Integer floor,
        @NotBlank @Size(max = 30) String roomType,
        @NotNull @Min(1) Integer capacity,
        Long hostelBlockId,
        @Size(max = 20) String block
) {

    public Room toEntity() {
        Room room = new Room();
        room.setRoomNumber(roomNumber);
        room.setFloor(floor);
        room.setRoomType(roomType);
        room.setCapacity(capacity);
        return room;
    }
}
