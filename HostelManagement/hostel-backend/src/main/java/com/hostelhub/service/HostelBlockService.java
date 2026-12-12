package com.hostelhub.service;

import com.hostelhub.entity.HostelBlock;
import com.hostelhub.exception.BusinessRuleViolationException;
import com.hostelhub.exception.DuplicateResourceException;
import com.hostelhub.exception.ResourceNotFoundException;
import com.hostelhub.repository.HostelBlockRepository;
import com.hostelhub.repository.RoomRepository;
import com.hostelhub.validation.EntityValidator;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional
public class HostelBlockService {

    private final HostelBlockRepository hostelBlockRepository;
    private final RoomRepository roomRepository;
    private final EntityValidator entityValidator;

    public HostelBlockService(
            HostelBlockRepository hostelBlockRepository,
            RoomRepository roomRepository,
            EntityValidator entityValidator
    ) {
        this.hostelBlockRepository = hostelBlockRepository;
        this.roomRepository = roomRepository;
        this.entityValidator = entityValidator;
    }

    public HostelBlock create(HostelBlock hostelBlock) {
        entityValidator.validate(hostelBlock);
        if (hostelBlockRepository.existsByCode(hostelBlock.getCode())) {
            throw new DuplicateResourceException(
                    "A hostel block with code '" + hostelBlock.getCode() + "' already exists."
            );
        }
        return hostelBlockRepository.save(hostelBlock);
    }

    @Transactional(readOnly = true)
    public List<HostelBlock> getAll() {
        return hostelBlockRepository.findAll();
    }

    @Transactional(readOnly = true)
    public HostelBlock getById(Long id) {
        return findHostelBlock(id);
    }

    @Transactional(readOnly = true)
    public HostelBlock getByCode(String code) {
        return hostelBlockRepository.findByCode(code)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Hostel block with code '" + code + "' was not found."
                ));
    }

    public HostelBlock update(Long id, HostelBlock updatedBlock) {
        HostelBlock existingBlock = hostelBlockRepository.findByIdForUpdate(id)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Hostel block with ID " + id + " was not found."
                ));

        entityValidator.validate(updatedBlock);
        if (hostelBlockRepository.existsByCodeAndIdNot(updatedBlock.getCode(), id)) {
            throw new DuplicateResourceException(
                    "A hostel block with code '" + updatedBlock.getCode() + "' already exists."
            );
        }

        existingBlock.setCode(updatedBlock.getCode());
        existingBlock.setName(updatedBlock.getName());
        return hostelBlockRepository.save(existingBlock);
    }

    public void delete(Long id) {
        HostelBlock hostelBlock = hostelBlockRepository.findByIdForUpdate(id)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Hostel block with ID " + id + " was not found."
                ));

        if (roomRepository.existsByHostelBlock_Id(id)) {
            throw new BusinessRuleViolationException(
                    "Cannot delete hostel block with ID " + id + " because it still contains rooms."
            );
        }

        hostelBlockRepository.delete(hostelBlock);
    }

    private HostelBlock findHostelBlock(Long id) {
        return hostelBlockRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Hostel block with ID " + id + " was not found."
                ));
    }
}
