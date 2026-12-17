package com.hostelhub.assignment6.dto;

import com.hostelhub.assignment6.entity.Student;

public record StudentResponse(
        Long id,
        String studentNumber,
        String name,
        String email,
        String phone,
        String department,
        Integer yearOfStudy
) {
    public static StudentResponse from(Student student) {
        return new StudentResponse(
                student.getId(),
                student.getStudentNumber(),
                student.getFullName(),
                student.getEmail(),
                student.getPhone(),
                student.getDepartment(),
                student.getYearOfStudy()
        );
    }
}
