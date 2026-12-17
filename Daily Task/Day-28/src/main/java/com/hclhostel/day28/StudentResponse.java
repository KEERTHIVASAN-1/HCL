package com.hclhostel.day28;

public record StudentResponse(Long id, String studentNumber, String name, String email) {
    public static StudentResponse from(Student student) {
        return new StudentResponse(
                student.getId(),
                student.getStudentNumber(),
                student.getName(),
                student.getEmail()
        );
    }
}
