package com.hostelhub.repository;

import com.hostelhub.entity.AccommodationApplication;
import com.hostelhub.entity.ApplicationStatus;
import jakarta.persistence.LockModeType;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface AccommodationApplicationRepository
        extends JpaRepository<AccommodationApplication, Long> {

    @Override
    @EntityGraph(attributePaths = {"student", "preferredBlock"})
    List<AccommodationApplication> findAll();

    @EntityGraph(attributePaths = {"student", "preferredBlock"})
    List<AccommodationApplication> findAllByStudent_IdOrderBySubmittedAtDesc(Long studentId);

    @Override
    @EntityGraph(attributePaths = {"student", "preferredBlock"})
    Optional<AccommodationApplication> findById(Long id);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select application from AccommodationApplication application "
            + "join fetch application.student left join fetch application.preferredBlock "
            + "where application.id = :id")
    Optional<AccommodationApplication> findByIdForUpdate(@Param("id") Long id);

    long countByStatus(ApplicationStatus status);
}
