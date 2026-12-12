package com.hostelhub.service;

import com.hostelhub.dto.RoomResponse;
import com.hostelhub.entity.HostelBlock;
import com.hostelhub.entity.Room;
import com.hostelhub.entity.Student;
import com.hostelhub.exception.BusinessRuleViolationException;
import com.hostelhub.exception.DuplicateResourceException;
import com.hostelhub.exception.ResourceNotFoundException;
import com.hostelhub.repository.HostelBlockRepository;
import com.hostelhub.repository.RoomRepository;
import com.hostelhub.repository.StudentRepository;
import com.hostelhub.validation.EntityValidator;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional
public class RoomService {

    private final RoomRepository roomRepository;
    private final HostelBlockRepository hostelBlockRepository;
    private final StudentRepository studentRepository;
    private final EntityValidator entityValidator;

    public RoomService(
            RoomRepository roomRepository,
            HostelBlockRepository hostelBlockRepository,
            StudentRepository studentRepository,
            EntityValidator entityValidator
    ) {
        this.roomRepository = roomRepository;
        this.hostelBlockRepository = hostelBlockRepository;
        this.studentRepository = studentRepository;
        this.entityValidator = entityValidator;
    }

    public Room create(Room room, Long hostelBlockId) {
        HostelBlock hostelBlock = findHostelBlockForUpdate(hostelBlockId);
        room.setHostelBlock(hostelBlock);
        entityValidator.validate(room);

        if (roomRepository.existsByHostelBlock_IdAndRoomNumber(
                hostelBlockId,
                room.getRoomNumber()
        )) {
            throw duplicateRoomNumber(room.getRoomNumber(), hostelBlockId);
        }

        return roomRepository.save(room);
    }

    @Transactional(readOnly = true)
    public List<Room> getAll() {
        return roomRepository.findAll();
    }

    @Transactional(readOnly = true)
    public Room getById(Long id) {
        return roomRepository.findById(id)
                .orElseThrow(() -> roomNotFound(id));
    }

    @Transactional(readOnly = true)
    public List<Room> getByHostelBlockId(Long hostelBlockId) {
        hostelBlockRepository.findById(hostelBlockId)
                .orElseThrow(() -> hostelBlockNotFound(hostelBlockId));
        return roomRepository.findAllByHostelBlock_Id(hostelBlockId);
    }

    @Transactional(readOnly = true)
    public long getOccupancyCount(Long roomId) {
        return studentRepository.countByRoom_Id(roomId);
    }

    @Transactional(readOnly = true)
    public List<RoomResponse> getAvailableRooms() {
        return roomRepository.findAvailableRooms();
    }

    @Transactional(readOnly = true)
    public List<Student> getStudentsByRoomId(Long roomId) {
        getById(roomId);
        return studentRepository.findAllByRoom_Id(roomId);
    }

    public Room update(Long id, Room updatedRoom, Long hostelBlockId) {
        Room existingRoom = findRoomForUpdate(id);
        HostelBlock hostelBlock = findHostelBlockForUpdate(hostelBlockId);
        updatedRoom.setHostelBlock(hostelBlock);
        entityValidator.validate(updatedRoom);

        if (roomRepository.existsByHostelBlock_IdAndRoomNumberAndIdNot(
                hostelBlockId,
                updatedRoom.getRoomNumber(),
                id
        )) {
            throw duplicateRoomNumber(updatedRoom.getRoomNumber(), hostelBlockId);
        }

        long assignedStudents = studentRepository.countByRoom_Id(id);
        if (updatedRoom.getCapacity() < assignedStudents) {
            throw new BusinessRuleViolationException(
                    "Room capacity cannot be reduced below its current occupancy of "
                            + assignedStudents + "."
            );
        }

        existingRoom.setRoomNumber(updatedRoom.getRoomNumber());
        existingRoom.setFloor(updatedRoom.getFloor());
        existingRoom.setRoomType(updatedRoom.getRoomType());
        existingRoom.setCapacity(updatedRoom.getCapacity());
        existingRoom.setHostelBlock(hostelBlock);
        return roomRepository.save(existingRoom);
    }

    public void delete(Long id) {
        Room room = findRoomForUpdate(id);
        long assignedStudents = studentRepository.countByRoom_Id(id);
        if (assignedStudents > 0) {
            throw new BusinessRuleViolationException(
                    "Cannot delete room with ID " + id + " because "
                            + assignedStudents + " student(s) are assigned to it."
            );
        }

        roomRepository.delete(room);
    }

    private Room findRoomForUpdate(Long id) {
        return roomRepository.findByIdForUpdate(id)
                .orElseThrow(() -> roomNotFound(id));
    }

    private HostelBlock findHostelBlockForUpdate(Long id) {
        return hostelBlockRepository.findByIdForUpdate(id)
                .orElseThrow(() -> hostelBlockNotFound(id));
    }

    private ResourceNotFoundException roomNotFound(Long id) {
        return new ResourceNotFoundException("Room with ID " + id + " was not found.");
    }

    private ResourceNotFoundException hostelBlockNotFound(Long id) {
        return new ResourceNotFoundException("Hostel block with ID " + id + " was not found.");
    }

    private DuplicateResourceException duplicateRoomNumber(String roomNumber, Long hostelBlockId) {
        return new DuplicateResourceException(
                "Room number '" + roomNumber + "' already exists in hostel block "
                        + hostelBlockId + "."
        );
    }
}
