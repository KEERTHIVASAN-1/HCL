package com.hostelhub.repository;

import com.hostelhub.entity.Student;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;

public interface StudentRepository extends JpaRepository<Student, Long> {

    @Override
    @EntityGraph(attributePaths = "room")
    List<Student> findAll();

    @Override
    @EntityGraph(attributePaths = "room")
    Optional<Student> findById(Long id);

    boolean existsByStudentNumber(String studentNumber);

    boolean existsByStudentNumberAndIdNot(String studentNumber, Long id);

    boolean existsByEmail(String email);

    boolean existsByEmailAndIdNot(String email, Long id);

    boolean existsByEmailIgnoreCaseAndIdNot(String email, Long id);

    @EntityGraph(attributePaths = "room")
    List<Student> findAllByRoom_Id(Long roomId);

    long countByRoom_Id(Long roomId);

    long countByRoom_IdAndIdNot(Long roomId, Long studentId);

    long countByRoomIsNotNull();
}
