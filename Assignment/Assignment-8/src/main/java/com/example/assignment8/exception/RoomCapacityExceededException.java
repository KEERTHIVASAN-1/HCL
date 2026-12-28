package com.example.assignment8.exception;

public class RoomCapacityExceededException extends RuntimeException {

    public RoomCapacityExceededException() {
        super("The requested allocation exceeds the room capacity.");
    }
}
