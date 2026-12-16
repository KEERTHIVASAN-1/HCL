package com.hclhostel.day27;

public class RoomNotFoundException extends RuntimeException {
    public RoomNotFoundException(Long id) {
        super("Room " + id + " was not found");
    }
}
