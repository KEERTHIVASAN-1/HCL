package com.hostelhub.assignment6.dto;

import com.hostelhub.assignment6.entity.Student;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record StudentRequest(
        @NotBlank @Size(max = 30) String studentNumber,
        @NotBlank @Size(max = 120) String name,
        @NotBlank @Email @Size(max = 255) String email,
        @Size(max = 30) String phone,
        @Size(max = 100) String department,
        @Min(1) Integer yearOfStudy
) {
    public Student toEntity() {
        Student student = new Student();
        student.setStudentNumber(studentNumber);
        student.setFullName(name);
        student.setEmail(email);
        student.setPhone(phone);
        student.setDepartment(department);
        student.setYearOfStudy(yearOfStudy);
        return student;
    }
}
