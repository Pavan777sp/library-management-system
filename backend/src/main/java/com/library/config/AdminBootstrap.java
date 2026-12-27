package com.library.config;

import com.library.entity.*;
import com.library.repository.AccountRepository;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

@Component
public class AdminBootstrap implements ApplicationRunner {
    private final AccountRepository accounts;
    private final PasswordEncoder encoder;
    private final String email;
    private final String password;
    public AdminBootstrap(AccountRepository accounts, PasswordEncoder encoder,
                          @Value("${app.admin.email}") String email,
                          @Value("${app.admin.password:}") String password) {
        this.accounts = accounts; this.encoder = encoder; this.email = email; this.password = password;
    }
    @Override public void run(ApplicationArguments args) {
        if (accounts.existsByEmailIgnoreCase(email)) return;
        if (password == null || password.length() < 12) {
            throw new IllegalStateException("Set ADMIN_PASSWORD to at least 12 characters before first startup.");
        }
        accounts.save(new Account(email.toLowerCase(), encoder.encode(password), Role.ADMIN, null));
    }
}
