package com.hostelhub.dto;

import com.hostelhub.entity.Student;

public record StudentResponse(
        Long id,
        String studentNumber,
        String name,
        String email,
        String phone,
        String department,
        Integer yearOfStudy,
        Long roomId
) {

    public static StudentResponse from(Student student) {
        Long roomId = student.getRoom() == null ? null : student.getRoom().getId();
        return new StudentResponse(
                student.getId(),
                student.getStudentNumber(),
                student.getFullName(),
                student.getEmail(),
                student.getPhone(),
                student.getDepartment(),
                student.getYearOfStudy(),
                roomId
        );
    }
}
