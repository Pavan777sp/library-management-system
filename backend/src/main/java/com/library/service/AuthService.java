package com.library.service;

import com.library.dto.ApiDtos.*;
import com.library.entity.*;
import com.library.exception.ConflictException;
import com.library.repository.*;
import com.library.security.JwtService;
import org.springframework.security.authentication.*;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class AuthService {
    private final AccountRepository accounts;
    private final LibraryMemberRepository members;
    private final PasswordEncoder encoder;
    private final AuthenticationManager authenticationManager;
    private final JwtService jwtService;

    public AuthService(AccountRepository accounts, LibraryMemberRepository members, PasswordEncoder encoder,
                       AuthenticationManager authenticationManager, JwtService jwtService) {
        this.accounts = accounts; this.members = members; this.encoder = encoder;
        this.authenticationManager = authenticationManager; this.jwtService = jwtService;
    }
    @Transactional
    public AuthResponse register(RegisterRequest r) {
        String email = r.email().trim().toLowerCase();
        if (accounts.existsByEmailIgnoreCase(email) || members.existsByEmailIgnoreCase(email))
            throw new ConflictException("An account or member with this email already exists.");
        LibraryMember member = members.save(new LibraryMember(r.name().trim(), email, r.contact()));
        Account account = accounts.save(new Account(email, encoder.encode(r.password()), Role.USER, member));
        return response(account);
    }
    public AuthResponse login(LoginRequest r) {
        authenticationManager.authenticate(new UsernamePasswordAuthenticationToken(r.email(), r.password()));
        Account account = accounts.findByEmailIgnoreCase(r.email())
            .orElseThrow(() -> new BadCredentialsException("Invalid email or password"));
        return response(account);
    }
    private AuthResponse response(Account a) {
        String token = jwtService.generate(a.getEmail(), a.getRole().name());
        return new AuthResponse(token, "Bearer", a.getEmail(), a.getRole().name(),
            a.getMember() == null ? null : a.getMember().getId(),
            a.getMember() == null ? "Administrator" : a.getMember().getName());
    }
}
