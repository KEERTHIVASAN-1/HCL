package com.example.assignment8.service;

import com.example.assignment8.entity.Room;
import com.example.assignment8.exception.RoomCapacityExceededException;
import com.example.assignment8.repository.RoomRepository;
import java.util.Optional;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class RoomAllocationServiceTest {

    @Mock
    private RoomRepository roomRepository;

    @InjectMocks
    private RoomAllocationService roomAllocationService;

    @Test
    void allocateCapturesTheRoomPassedToTheRepository() {
        Room room = new Room("A-101", 4);
        when(roomRepository.findById(7L)).thenReturn(Optional.of(room));
        when(roomRepository.save(any(Room.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        Room result = roomAllocationService.allocate(7L, 2);

        ArgumentCaptor<Room> captor = ArgumentCaptor.forClass(Room.class);
        verify(roomRepository).save(captor.capture());
        Room capturedRoom = captor.getValue();
        assertEquals(2, capturedRoom.getOccupied());
        assertEquals(2, result.getOccupied());
    }

    @Test
    void allocateRejectsCapacityViolationWithoutSaving() {
        Room room = new Room("A-101", 4);
        room.setOccupied(3);
        when(roomRepository.findById(7L)).thenReturn(Optional.of(room));

        assertThrows(
                RoomCapacityExceededException.class,
                () -> roomAllocationService.allocate(7L, 2)
        );

        verify(roomRepository, never()).save(any(Room.class));
    }
}
