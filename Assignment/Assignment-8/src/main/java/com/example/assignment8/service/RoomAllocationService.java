package com.example.assignment8.service;

import com.example.assignment8.entity.Room;
import com.example.assignment8.exception.RoomCapacityExceededException;
import com.example.assignment8.exception.RoomNotFoundException;
import com.example.assignment8.repository.RoomRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional
public class RoomAllocationService {

    private final RoomRepository roomRepository;

    public RoomAllocationService(RoomRepository roomRepository) {
        this.roomRepository = roomRepository;
    }

    public Room createRoom(String roomNumber, int capacity) {
        if (capacity < RoomCapacityRules.MINIMUM_CAPACITY) {
            throw new IllegalArgumentException("Room capacity must be at least 1.");
        }
        if (roomRepository.existsByRoomNumber(roomNumber)) {
            throw new IllegalArgumentException("Room number already exists.");
        }
        return roomRepository.save(new Room(roomNumber, capacity));
    }

    public Room allocate(Long roomId, int requestedBeds) {
        if (requestedBeds < RoomCapacityRules.MINIMUM_ALLOCATION) {
            throw new IllegalArgumentException("Requested beds must be at least 1.");
        }

        Room room = roomRepository.findById(roomId)
                .orElseThrow(() -> new RoomNotFoundException(roomId));

        if (!RoomCapacityRules.canAllocate(
                room.getOccupied(),
                room.getCapacity(),
                requestedBeds
        )) {
            throw new RoomCapacityExceededException();
        }

        room.setOccupied(room.getOccupied() + requestedBeds);
        return roomRepository.save(room);
    }

    @Transactional(readOnly = true)
    public Room getById(Long roomId) {
        return roomRepository.findById(roomId)
                .orElseThrow(() -> new RoomNotFoundException(roomId));
    }
}
