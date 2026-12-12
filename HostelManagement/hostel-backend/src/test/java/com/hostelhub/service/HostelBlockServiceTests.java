package com.hostelhub.service;

import com.hostelhub.entity.HostelBlock;
import com.hostelhub.exception.BusinessRuleViolationException;
import com.hostelhub.exception.DuplicateResourceException;
import com.hostelhub.repository.HostelBlockRepository;
import com.hostelhub.repository.RoomRepository;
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
class HostelBlockServiceTests {

    @Mock
    private HostelBlockRepository hostelBlockRepository;

    @Mock
    private RoomRepository roomRepository;

    @Mock
    private EntityValidator entityValidator;

    @InjectMocks
    private HostelBlockService hostelBlockService;

    @Test
    void createRejectsDuplicateBlockCode() {
        HostelBlock hostelBlock = new HostelBlock();
        hostelBlock.setCode("A");
        when(hostelBlockRepository.existsByCode("A")).thenReturn(true);

        assertThrows(
                DuplicateResourceException.class,
                () -> hostelBlockService.create(hostelBlock)
        );
        verify(hostelBlockRepository, never()).save(any(HostelBlock.class));
    }

    @Test
    void deleteRejectsBlockThatStillHasRooms() {
        when(hostelBlockRepository.findByIdForUpdate(1L))
                .thenReturn(Optional.of(new HostelBlock()));
        when(roomRepository.existsByHostelBlock_Id(1L)).thenReturn(true);

        assertThrows(
                BusinessRuleViolationException.class,
                () -> hostelBlockService.delete(1L)
        );
        verify(hostelBlockRepository, never()).delete(any(HostelBlock.class));
    }
}
