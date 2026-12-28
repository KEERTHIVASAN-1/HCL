package com.example.assignment8.exception;

public class RoomNotFoundException extends RuntimeException {

    public RoomNotFoundException(Long roomId) {
        super("Room with ID " + roomId + " was not found.");
    }
}
