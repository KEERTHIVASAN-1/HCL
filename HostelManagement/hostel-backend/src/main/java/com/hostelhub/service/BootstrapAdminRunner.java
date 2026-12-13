package com.hostelhub.service;

import com.hostelhub.entity.Account;
import com.hostelhub.entity.AccountRole;
import com.hostelhub.repository.AccountRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

@Component
public class BootstrapAdminRunner implements ApplicationRunner {

    private static final Logger logger = LoggerFactory.getLogger(BootstrapAdminRunner.class);

    private final AccountRepository accountRepository;
    private final PasswordEncoder passwordEncoder;
    private final String email;
    private final String password;

    public BootstrapAdminRunner(
            AccountRepository accountRepository,
            PasswordEncoder passwordEncoder,
            @Value("${hostelhub.bootstrap-admin.email:}") String email,
            @Value("${hostelhub.bootstrap-admin.password:}") String password
    ) {
        this.accountRepository = accountRepository;
        this.passwordEncoder = passwordEncoder;
        this.email = email.trim();
        this.password = password;
    }

    @Override
    @Transactional
    public void run(ApplicationArguments args) {
        if (email.isBlank() && password.isBlank()) {
            logger.warn("No bootstrap administrator configured; admin access must be provisioned securely.");
            return;
        }
        if (email.isBlank() || password.isBlank() || password.length() < 12 || password.length() > 72) {
            throw new IllegalStateException(
                    "Configure both bootstrap administrator values and use a password from 12 to 72 characters."
            );
        }
        if (accountRepository.existsByEmailIgnoreCase(email)
                || accountRepository.existsByRole(AccountRole.ADMIN)) {
            return;
        }
        Account account = new Account(
                email,
                "HostelHub Administrator",
                passwordEncoder.encode(password),
                AccountRole.ADMIN
        );
        accountRepository.save(account);
        logger.info("Created the environment-configured bootstrap administrator account.");
    }
}
