package com.hostelhub.repository;

import com.hostelhub.entity.Account;
import com.hostelhub.entity.AccountRole;
import java.util.Optional;
import java.util.List;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;

public interface AccountRepository extends JpaRepository<Account, Long> {

    @EntityGraph(attributePaths = "student")
    Optional<Account> findByEmailIgnoreCase(String email);

    boolean existsByEmailIgnoreCase(String email);

    boolean existsByRole(AccountRole role);

    @EntityGraph(attributePaths = "student")
    Optional<Account> findByStudent_Id(Long studentId);

    @EntityGraph(attributePaths = "student")
    List<Account> findAllByRole(AccountRole role);
}
