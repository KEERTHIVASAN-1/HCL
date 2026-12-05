package com.hclhostel.day17;

import java.util.Map;

public final class HostelAllocationService {
    private final Map<String, Room> rooms;

    public HostelAllocationService(Map<String, Room> rooms) {
        this.rooms = Map.copyOf(rooms);
    }

    public Allocation allocate(String residentId, String roomId) {
        if (residentId == null || residentId.isBlank()) {
            throw new IllegalArgumentException("Resident ID must not be blank");
        }
        if (roomId == null || roomId.isBlank()) {
            throw new IllegalArgumentException("Room ID must not be blank");
        }

        Room room = rooms.get(roomId);
        if (room == null) {
            throw new IllegalArgumentException("Unknown room: " + roomId);
        }
        if (room.availableBeds() <= 0) {
            throw new IllegalStateException("Room has no available beds: " + roomId);
        }

        return new Allocation(residentId, roomId);
    }

    public Allocation legacyAllocate(String residentId, String roomId) {
        Room room = rooms.get(roomId);
        room.availableBeds();
        return new Allocation(residentId, roomId);
    }

    public record Room(int availableBeds) {
    }

    public record Allocation(String residentId, String roomId) {
    }
}
