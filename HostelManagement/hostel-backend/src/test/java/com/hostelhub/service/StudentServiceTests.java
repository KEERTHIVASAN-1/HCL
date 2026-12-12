package com.hostelhub.service;

import com.hostelhub.entity.Room;
import com.hostelhub.entity.Student;
import com.hostelhub.exception.BusinessRuleViolationException;
import com.hostelhub.exception.DuplicateResourceException;
import com.hostelhub.exception.ResourceNotFoundException;
import com.hostelhub.repository.RoomRepository;
import com.hostelhub.repository.StudentRepository;
import com.hostelhub.validation.EntityValidator;
import java.util.Optional;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class StudentServiceTests {

    @Mock
    private StudentRepository studentRepository;

    @Mock
    private RoomRepository roomRepository;

    @Mock
    private EntityValidator entityValidator;

    @InjectMocks
    private StudentService studentService;

    @Test
    void createAllowsStudentWithoutRoom() {
        Student student = validStudent();
        when(studentRepository.save(any(Student.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        Student savedStudent = studentService.create(student, null);

        assertNull(savedStudent.getRoom());
        verify(studentRepository).save(student);
    }

    @Test
    void createRejectsNonexistentRoom() {
        when(roomRepository.findByIdForUpdate(4L)).thenReturn(Optional.empty());

        assertThrows(
                ResourceNotFoundException.class,
                () -> studentService.create(validStudent(), 4L)
        );
        verify(studentRepository, never()).save(any(Student.class));
    }

    @Test
    void createRejectsAssignmentWhenRoomIsFull() {
        when(roomRepository.findByIdForUpdate(4L)).thenReturn(Optional.of(roomWithCapacity(1)));
        when(studentRepository.countByRoom_Id(4L)).thenReturn(1L);

        assertThrows(
                BusinessRuleViolationException.class,
                () -> studentService.create(validStudent(), 4L)
        );
        verify(studentRepository, never()).save(any(Student.class));
    }

    @Test
    void updateDoesNotCountCurrentStudentAgainstRoomCapacity() {
        Student existingStudent = validStudent();
        Room room = roomWithCapacity(1);
        when(studentRepository.findById(8L)).thenReturn(Optional.of(existingStudent));
        when(roomRepository.findByIdForUpdate(4L)).thenReturn(Optional.of(room));
        when(studentRepository.countByRoom_IdAndIdNot(4L, 8L)).thenReturn(0L);
        when(studentRepository.save(any(Student.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        Student updatedStudent = studentService.update(8L, validStudent(), 4L);

        assertSame(room, updatedStudent.getRoom());
    }

    @Test
    void updateRejectsAssignmentWhenOtherStudentsFillRoom() {
        when(studentRepository.findById(8L)).thenReturn(Optional.of(validStudent()));
        when(roomRepository.findByIdForUpdate(4L))
                .thenReturn(Optional.of(roomWithCapacity(1)));
        when(studentRepository.countByRoom_IdAndIdNot(4L, 8L)).thenReturn(1L);

        assertThrows(
                BusinessRuleViolationException.class,
                () -> studentService.update(8L, validStudent(), 4L)
        );
        verify(studentRepository, never()).save(any(Student.class));
    }

    @Test
    void updateCanRemoveStudentFromRoom() {
        Student existingStudent = validStudent();
        existingStudent.setRoom(roomWithCapacity(2));
        when(studentRepository.findById(8L)).thenReturn(Optional.of(existingStudent));
        when(studentRepository.save(any(Student.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        Student updatedStudent = studentService.update(8L, validStudent(), null);

        assertNull(updatedStudent.getRoom());
    }

    @Test
    void createRejectsDuplicateEmail() {
        when(studentRepository.existsByStudentNumber("S-1")).thenReturn(false);
        when(studentRepository.existsByEmail("student@example.edu")).thenReturn(true);

        assertThrows(
                DuplicateResourceException.class,
                () -> studentService.create(validStudent(), null)
        );
        verify(studentRepository, never()).save(any(Student.class));
    }

    private Student validStudent() {
        Student student = new Student();
        student.setStudentNumber("S-1");
        student.setFullName("Test Student");
        student.setEmail("student@example.edu");
        return student;
    }

    private Room roomWithCapacity(int capacity) {
        Room room = new Room();
        room.setCapacity(capacity);
        return room;
    }
}
