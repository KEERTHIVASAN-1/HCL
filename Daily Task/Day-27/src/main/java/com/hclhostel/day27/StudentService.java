package com.hclhostel.day27;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class StudentService {
    private final StudentRepository studentRepository;
    private final RoomRepository roomRepository;

    public StudentService(StudentRepository studentRepository, RoomRepository roomRepository) {
        this.studentRepository = studentRepository;
        this.roomRepository = roomRepository;
    }

    @Transactional(readOnly = true)
    public Page<StudentResponse> findStudents(String name, Long roomId, Pageable pageable) {
        boolean hasName = name != null && !name.isBlank();
        Page<Student> students;
        if (hasName && roomId != null) {
            students = studentRepository.findByNameContainingIgnoreCaseAndRoom_Id(
                    name.strip(), roomId, pageable);
        } else if (hasName) {
            students = studentRepository.findByNameContainingIgnoreCase(name.strip(), pageable);
        } else if (roomId != null) {
            students = studentRepository.findByRoom_Id(roomId, pageable);
        } else {
            students = studentRepository.findAll(pageable);
        }
        return students.map(StudentResponse::from);
    }

    @Transactional(readOnly = true)
    public StudentResponse findById(Long id) {
        Student student = studentRepository.findById(id)
                .orElseThrow(() -> new StudentNotFoundException(id));
        return StudentResponse.from(student);
    }

    @Transactional
    public StudentResponse create(CreateStudentRequest request) {
        Room room = roomRepository.findById(request.roomId())
                .orElseThrow(() -> new RoomNotFoundException(request.roomId()));
        Student student = studentRepository.save(
                new Student(request.name().strip(), request.email().strip(), room));
        return StudentResponse.from(student);
    }
}
