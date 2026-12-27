package com.library.entity;

import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "books", indexes = {
    @Index(name = "idx_book_title", columnList = "title"),
    @Index(name = "idx_book_author", columnList = "author"),
    @Index(name = "idx_book_category", columnList = "category")
})
public class Book {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @Column(nullable = false, length = 255)
    private String title;
    @Column(nullable = false, length = 150)
    private String author;
    @Column(length = 100)
    private String category;
    @Column(nullable = false)
    private int totalCopies;
    @Column(nullable = false)
    private int availableCopies;
    @Column(nullable = false)
    private boolean active = true;
    @Column(nullable = false, updatable = false)
    private LocalDateTime createdAt = LocalDateTime.now();

    protected Book() {}
    public Book(String title, String author, String category, int totalCopies) {
        this.title = title; this.author = author; this.category = category;
        this.totalCopies = totalCopies; this.availableCopies = totalCopies;
    }
    public Long getId() { return id; }
    public String getTitle() { return title; }
    public String getAuthor() { return author; }
    public String getCategory() { return category; }
    public int getTotalCopies() { return totalCopies; }
    public int getAvailableCopies() { return availableCopies; }
    public boolean isActive() { return active; }
    public LocalDateTime getCreatedAt() { return createdAt; }
    public void update(String title, String author, String category, int totalCopies) {
        int issued = this.totalCopies - this.availableCopies;
        if (totalCopies < issued) throw new IllegalArgumentException("Total copies cannot be less than currently issued copies (" + issued + ").");
        this.title = title; this.author = author; this.category = category;
        this.totalCopies = totalCopies; this.availableCopies = totalCopies - issued;
    }
    public void issueOne() {
        if (!active || availableCopies <= 0) throw new IllegalStateException("No copies are currently available.");
        availableCopies--;
    }
    public void returnOne() {
        if (availableCopies >= totalCopies) throw new IllegalStateException("All copies are already in the library.");
        availableCopies++;
    }
    public void deactivate() { this.active = false; }
}
