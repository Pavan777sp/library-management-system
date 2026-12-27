package com.library.entity;

import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "library_members", indexes = @Index(name = "idx_member_email", columnList = "email", unique = true))
public class LibraryMember {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @Column(nullable = false, length = 150) private String name;
    @Column(nullable = false, unique = true, length = 150) private String email;
    @Column(length = 25) private String contact;
    @Column(nullable = false) private boolean active = true;
    @Column(nullable = false, updatable = false) private LocalDateTime createdAt = LocalDateTime.now();

    protected LibraryMember() {}
    public LibraryMember(String name, String email, String contact) {
        this.name = name; this.email = email; this.contact = contact;
    }
    public Long getId() { return id; }
    public String getName() { return name; }
    public String getEmail() { return email; }
    public String getContact() { return contact; }
    public boolean isActive() { return active; }
    public LocalDateTime getCreatedAt() { return createdAt; }
    public void update(String name, String email, String contact) {
        this.name = name; this.email = email; this.contact = contact;
    }
    public void deactivate() { this.active = false; }
}
