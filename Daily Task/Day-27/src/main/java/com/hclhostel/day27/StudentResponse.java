package com.hclhostel.day27;

public record StudentResponse(Long id, String name, String email, String roomNumber) {
    public static StudentResponse from(Student student) {
        return new StudentResponse(
                student.getId(),
                student.getName(),
                student.getEmail(),
                student.getRoom().getRoomNumber());
    }
}
