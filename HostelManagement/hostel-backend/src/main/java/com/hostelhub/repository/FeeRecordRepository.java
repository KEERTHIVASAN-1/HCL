package com.hostelhub.repository;

import com.hostelhub.entity.FeeRecord;
import jakarta.persistence.LockModeType;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface FeeRecordRepository extends JpaRepository<FeeRecord, Long> {

    @Override
    @EntityGraph(attributePaths = "student")
    List<FeeRecord> findAll();

    @EntityGraph(attributePaths = "student")
    List<FeeRecord> findAllByStudent_IdOrderByDueDateAsc(Long studentId);

    @Override
    @EntityGraph(attributePaths = "student")
    Optional<FeeRecord> findById(Long id);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select fee from FeeRecord fee join fetch fee.student where fee.id = :id")
    Optional<FeeRecord> findByIdForUpdate(@Param("id") Long id);

    long countById(Long id);
}
