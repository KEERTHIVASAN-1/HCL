package com.hclhostel.day27;

public class StudentNotFoundException extends RuntimeException {
    public StudentNotFoundException(Long id) {
        super("Student " + id + " was not found");
    }
}
