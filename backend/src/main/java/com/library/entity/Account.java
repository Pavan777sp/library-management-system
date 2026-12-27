package com.library.entity;

import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "accounts", indexes = @Index(name = "idx_account_email", columnList = "email", unique = true))
public class Account {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @Column(nullable = false, unique = true, length = 150) private String email;
    @Column(nullable = false, length = 100) private String passwordHash;
    @Enumerated(EnumType.STRING) @Column(nullable = false, length = 20) private Role role;
    @OneToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "member_id", unique = true)
    private LibraryMember member;
    @Column(nullable = false) private boolean enabled = true;
    @Column(nullable = false, updatable = false) private LocalDateTime createdAt = LocalDateTime.now();

    protected Account() {}
    public Account(String email, String passwordHash, Role role, LibraryMember member) {
        this.email = email; this.passwordHash = passwordHash; this.role = role; this.member = member;
    }
    public Long getId() { return id; }
    public String getEmail() { return email; }
    public String getPasswordHash() { return passwordHash; }
    public Role getRole() { return role; }
    public LibraryMember getMember() { return member; }
    public boolean isEnabled() { return enabled; }
    public void setPasswordHash(String value) { this.passwordHash = value; }
    public void disable() { this.enabled = false; }
}
