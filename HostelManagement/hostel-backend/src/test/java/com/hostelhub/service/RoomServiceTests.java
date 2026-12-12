package com.hostelhub.service;

import com.hostelhub.entity.HostelBlock;
import com.hostelhub.entity.Room;
import com.hostelhub.exception.BusinessRuleViolationException;
import com.hostelhub.exception.DuplicateResourceException;
import com.hostelhub.exception.ResourceNotFoundException;
import com.hostelhub.repository.HostelBlockRepository;
import com.hostelhub.repository.RoomRepository;
import com.hostelhub.repository.StudentRepository;
import com.hostelhub.validation.EntityValidator;
import java.util.Optional;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class RoomServiceTests {

    @Mock
    private RoomRepository roomRepository;

    @Mock
    private HostelBlockRepository hostelBlockRepository;

    @Mock
    private StudentRepository studentRepository;

    @Mock
    private EntityValidator entityValidator;

    @InjectMocks
    private RoomService roomService;

    @Test
    void createRejectsMissingHostelBlock() {
        when(hostelBlockRepository.findByIdForUpdate(7L)).thenReturn(Optional.empty());

        assertThrows(
                ResourceNotFoundException.class,
                () -> roomService.create(new Room(), 7L)
        );
        verify(roomRepository, never()).save(any(Room.class));
    }

    @Test
    void createRejectsDuplicateRoomNumberWithinBlock() {
        when(hostelBlockRepository.findByIdForUpdate(7L))
                .thenReturn(Optional.of(new HostelBlock()));
        when(roomRepository.existsByHostelBlock_IdAndRoomNumber(7L, "101"))
                .thenReturn(true);
        Room room = validRoom("101", 2);

        assertThrows(
                DuplicateResourceException.class,
                () -> roomService.create(room, 7L)
        );
        verify(roomRepository, never()).save(any(Room.class));
    }

    @Test
    void updateRejectsCapacityBelowCurrentOccupancy() {
        when(roomRepository.findByIdForUpdate(4L)).thenReturn(Optional.of(new Room()));
        when(hostelBlockRepository.findByIdForUpdate(7L))
                .thenReturn(Optional.of(new HostelBlock()));
        when(roomRepository.existsByHostelBlock_IdAndRoomNumberAndIdNot(7L, "101", 4L))
                .thenReturn(false);
        when(studentRepository.countByRoom_Id(4L)).thenReturn(3L);

        assertThrows(
                BusinessRuleViolationException.class,
                () -> roomService.update(4L, validRoom("101", 2), 7L)
        );
        verify(roomRepository, never()).save(any(Room.class));
    }

    @Test
    void deleteRejectsRoomWithAssignedStudents() {
        when(roomRepository.findByIdForUpdate(4L)).thenReturn(Optional.of(new Room()));
        when(studentRepository.countByRoom_Id(4L)).thenReturn(1L);

        assertThrows(
                BusinessRuleViolationException.class,
                () -> roomService.delete(4L)
        );
        verify(roomRepository, never()).delete(any(Room.class));
    }

    private Room validRoom(String number, int capacity) {
        Room room = new Room();
        room.setRoomNumber(number);
        room.setFloor(1);
        room.setRoomType("Standard");
        room.setCapacity(capacity);
        return room;
    }
}
