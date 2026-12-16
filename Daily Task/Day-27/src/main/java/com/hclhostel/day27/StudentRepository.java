package com.hclhostel.day27;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

public interface StudentRepository extends JpaRepository<Student, Long> {
    Page<Student> findByNameContainingIgnoreCase(String name, Pageable pageable);

    Page<Student> findByRoom_Id(Long roomId, Pageable pageable);

    Page<Student> findByNameContainingIgnoreCaseAndRoom_Id(
            String name, Long roomId, Pageable pageable);
}
