package com.hostelhub.repository;

import com.hostelhub.entity.Complaint;
import jakarta.persistence.LockModeType;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface ComplaintRepository extends JpaRepository<Complaint, Long> {

    @Override
    @EntityGraph(attributePaths = "student")
    List<Complaint> findAll();

    @EntityGraph(attributePaths = "student")
    List<Complaint> findAllByStudent_IdOrderByCreatedAtDesc(Long studentId);

    @Override
    @EntityGraph(attributePaths = "student")
    Optional<Complaint> findById(Long id);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select complaint from Complaint complaint join fetch complaint.student "
            + "where complaint.id = :id")
    Optional<Complaint> findByIdForUpdate(@Param("id") Long id);

    long countByStatus(com.hostelhub.entity.ComplaintStatus status);
}
