package com.hostelhub.repository;

import com.hostelhub.entity.HostelBlock;
import java.util.Optional;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface HostelBlockRepository extends JpaRepository<HostelBlock, Long> {

    boolean existsByCode(String code);

    boolean existsByCodeAndIdNot(String code, Long id);

    Optional<HostelBlock> findByCode(String code);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select h from HostelBlock h where h.id = :id")
    Optional<HostelBlock> findByIdForUpdate(@Param("id") Long id);
}
