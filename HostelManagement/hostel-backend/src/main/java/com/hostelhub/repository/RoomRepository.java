package com.hostelhub.repository;

import com.hostelhub.dto.RoomResponse;
import com.hostelhub.entity.Room;
import jakarta.persistence.LockModeType;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface RoomRepository extends JpaRepository<Room, Long> {

    @Override
    @EntityGraph(attributePaths = "hostelBlock")
    List<Room> findAll();

    @Override
    @EntityGraph(attributePaths = "hostelBlock")
    Optional<Room> findById(Long id);

    boolean existsByHostelBlock_IdAndRoomNumber(Long hostelBlockId, String roomNumber);

    boolean existsByHostelBlock_IdAndRoomNumberAndIdNot(
            Long hostelBlockId,
            String roomNumber,
            Long id
    );

    @EntityGraph(attributePaths = "hostelBlock")
    List<Room> findAllByHostelBlock_Id(Long hostelBlockId);

    boolean existsByHostelBlock_Id(Long hostelBlockId);

    @Query("""
            select new com.hostelhub.dto.RoomResponse(
                r.id,
                r.roomNumber,
                b.code,
                b.id,
                r.floor,
                r.roomType,
                r.capacity,
                count(s.id),
                r.capacity - count(s.id)
            )
            from Room r
            join r.hostelBlock b
            left join Student s on s.room = r
            group by r.id, r.roomNumber, b.code, b.id, r.floor, r.roomType, r.capacity
            having count(s.id) < r.capacity
            order by b.code, r.roomNumber
            """)
    List<RoomResponse> findAvailableRooms();

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @EntityGraph(attributePaths = "hostelBlock")
    @Query("select r from Room r where r.id = :id")
    Optional<Room> findByIdForUpdate(@Param("id") Long id);

    @Query("select coalesce(sum(room.capacity), 0) from Room room")
    long sumCapacity();
}
