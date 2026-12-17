package com.hostelhub.assignment6.service;

import com.hostelhub.assignment6.dto.StudentPatchRequest;
import com.hostelhub.assignment6.dto.StudentRequest;
import com.hostelhub.assignment6.entity.Student;
import com.hostelhub.assignment6.exception.DuplicateResourceException;
import com.hostelhub.assignment6.exception.ResourceNotFoundException;
import com.hostelhub.assignment6.repository.StudentRepository;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional
public class StudentService {
    private final StudentRepository studentRepository;

    public StudentService(StudentRepository studentRepository) {
        this.studentRepository = studentRepository;
    }

    public Student create(StudentRequest request) {
        Student student = request.toEntity();
        ensureUnique(student.getStudentNumber(), student.getEmail(), null);
        return studentRepository.save(student);
    }

    @Transactional(readOnly = true)
    public List<Student> getAll() {
        return studentRepository.findAll();
    }

    @Transactional(readOnly = true)
    public Student getById(Long id) {
        return findById(id);
    }

    public Student update(Long id, StudentRequest request) {
        Student existing = findById(id);
        Student updated = request.toEntity();
        ensureUnique(updated.getStudentNumber(), updated.getEmail(), id);
        existing.setStudentNumber(updated.getStudentNumber());
        existing.setFullName(updated.getFullName());
        existing.setEmail(updated.getEmail());
        existing.setPhone(updated.getPhone());
        existing.setDepartment(updated.getDepartment());
        existing.setYearOfStudy(updated.getYearOfStudy());
        return studentRepository.save(existing);
    }

    public Student patch(Long id, StudentPatchRequest request) {
        Student existing = findById(id);
        if (hasText(request.studentNumber())) existing.setStudentNumber(requireText(request.studentNumber()));
        if (hasText(request.name())) existing.setFullName(requireText(request.name()));
        if (hasText(request.email())) existing.setEmail(requireText(request.email()));
        if (request.phone() != null) existing.setPhone(request.phone());
        if (request.department() != null) existing.setDepartment(request.department());
        if (request.yearOfStudy() != null) existing.setYearOfStudy(request.yearOfStudy());
        ensureUnique(existing.getStudentNumber(), existing.getEmail(), id);
        return studentRepository.save(existing);
    }

    public void delete(Long id) {
        studentRepository.delete(findById(id));
    }

    private Student findById(Long id) {
        return studentRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Student with ID " + id + " was not found."));
    }

    private void ensureUnique(String studentNumber, String email, Long id) {
        boolean numberExists = id == null
                ? studentRepository.existsByStudentNumber(studentNumber)
                : studentRepository.existsByStudentNumberAndIdNot(studentNumber, id);
        if (numberExists) {
            throw new DuplicateResourceException("A student with number '" + studentNumber + "' already exists.");
        }
        boolean emailExists = id == null
                ? studentRepository.existsByEmail(email)
                : studentRepository.existsByEmailAndIdNot(email, id);
        if (emailExists) {
            throw new DuplicateResourceException("A student with email '" + email + "' already exists.");
        }
    }

    private boolean hasText(String value) {
        return value != null;
    }

    private String requireText(String value) {
        if (value.isBlank()) {
            throw new IllegalArgumentException("Text fields cannot be blank.");
        }
        return value;
    }
}
