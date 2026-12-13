package com.hostelhub.repository;

import com.hostelhub.entity.NotificationRecord;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;

public interface NotificationRecordRepository extends JpaRepository<NotificationRecord, Long> {

    @EntityGraph(attributePaths = "account")
    List<NotificationRecord> findAllByAccount_IdOrderByCreatedAtDesc(Long accountId);

    @EntityGraph(attributePaths = "account")
    Optional<NotificationRecord> findByIdAndAccount_Id(Long id, Long accountId);

    long countByAccount_IdAndReadAtIsNull(Long accountId);
}
