package com.hostelhub.service;

import com.hostelhub.entity.Room;
import com.hostelhub.entity.Student;
import com.hostelhub.exception.BusinessRuleViolationException;
import com.hostelhub.exception.DuplicateResourceException;
import com.hostelhub.exception.ResourceNotFoundException;
import com.hostelhub.repository.RoomRepository;
import com.hostelhub.repository.StudentRepository;
import com.hostelhub.validation.EntityValidator;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional
public class StudentService {

    private final StudentRepository studentRepository;
    private final RoomRepository roomRepository;
    private final EntityValidator entityValidator;

    public StudentService(
            StudentRepository studentRepository,
            RoomRepository roomRepository,
            EntityValidator entityValidator
    ) {
        this.studentRepository = studentRepository;
        this.roomRepository = roomRepository;
        this.entityValidator = entityValidator;
    }

    public Student create(Student student, Long roomId) {
        Room room = findRoomForAssignment(roomId);
        student.setRoom(room);
        entityValidator.validate(student);
        ensureStudentNumberIsAvailable(student.getStudentNumber(), null);
        ensureEmailIsAvailable(student.getEmail(), null);

        if (room != null) {
            ensureRoomHasCapacity(roomId, room, null);
        }

        return studentRepository.save(student);
    }

    @Transactional(readOnly = true)
    public List<Student> getAll() {
        return studentRepository.findAll();
    }

    @Transactional(readOnly = true)
    public Student getById(Long id) {
        return findStudent(id);
    }

    public Student assignRoom(Long studentId, Long roomId) {
        Student student = findStudent(studentId);
        Room room = findRoomForAssignment(roomId);

        if (roomId.equals(student.getRoom() == null ? null : student.getRoom().getId())) {
            return student;
        }

        ensureRoomHasCapacity(roomId, room, studentId);
        student.setRoom(room);
        return studentRepository.save(student);
    }

    public void vacateRoom(Long studentId) {
        Student student = findStudent(studentId);
        student.setRoom(null);
        studentRepository.save(student);
    }

    public Student update(Long id, Student updatedStudent, Long roomId) {
        Student existingStudent = findStudent(id);
        Room room = findRoomForAssignment(roomId);

        entityValidator.validate(updatedStudent);
        ensureStudentNumberIsAvailable(updatedStudent.getStudentNumber(), id);
        ensureEmailIsAvailable(updatedStudent.getEmail(), id);

        if (room != null) {
            ensureRoomHasCapacity(roomId, room, id);
        }

        existingStudent.setStudentNumber(updatedStudent.getStudentNumber());
        existingStudent.setFullName(updatedStudent.getFullName());
        existingStudent.setEmail(updatedStudent.getEmail());
        existingStudent.setPhone(updatedStudent.getPhone());
        existingStudent.setDepartment(updatedStudent.getDepartment());
        existingStudent.setYearOfStudy(updatedStudent.getYearOfStudy());
        existingStudent.setRoom(room);
        return studentRepository.save(existingStudent);
    }

    public void delete(Long id) {
        Student student = findStudent(id);
        studentRepository.delete(student);
    }

    private Student findStudent(Long id) {
        return studentRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Student with ID " + id + " was not found."
                ));
    }

    private Room findRoomForAssignment(Long roomId) {
        if (roomId == null) {
            return null;
        }

        return roomRepository.findByIdForUpdate(roomId)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Room with ID " + roomId + " was not found."
                ));
    }

    private void ensureStudentNumberIsAvailable(String studentNumber, Long currentStudentId) {
        boolean alreadyExists = currentStudentId == null
                ? studentRepository.existsByStudentNumber(studentNumber)
                : studentRepository.existsByStudentNumberAndIdNot(studentNumber, currentStudentId);

        if (alreadyExists) {
            throw new DuplicateResourceException(
                    "A student with number '" + studentNumber + "' already exists."
            );
        }
    }

    private void ensureEmailIsAvailable(String email, Long currentStudentId) {
        boolean alreadyExists = currentStudentId == null
                ? studentRepository.existsByEmail(email)
                : studentRepository.existsByEmailAndIdNot(email, currentStudentId);

        if (alreadyExists) {
            throw new DuplicateResourceException(
                    "A student with email '" + email + "' already exists."
            );
        }
    }

    private void ensureRoomHasCapacity(Long roomId, Room room, Long currentStudentId) {
        long assignedStudents = currentStudentId == null
                ? studentRepository.countByRoom_Id(roomId)
                : studentRepository.countByRoom_IdAndIdNot(roomId, currentStudentId);

        if (assignedStudents >= room.getCapacity()) {
            throw new BusinessRuleViolationException(
                    "Room with ID " + roomId + " is at capacity ("
                            + room.getCapacity() + " student(s))."
            );
        }
    }
}
