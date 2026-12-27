package com.library.entity;

import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.LocalDate;

@Entity
@Table(name = "issue_records", indexes = {
    @Index(name = "idx_issue_user", columnList = "user_id"),
    @Index(name = "idx_issue_book", columnList = "book_id"),
    @Index(name = "idx_issue_due", columnList = "due_date")
})
public class IssueRecord {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "book_id", nullable = false)
    private Book book;
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "user_id", nullable = false)
    private LibraryMember user;
    @Column(nullable = false) private LocalDate issueDate;
    @Column(nullable = false) private LocalDate dueDate;
    private LocalDate returnDate;
    @Column(nullable = false, precision = 10, scale = 2) private BigDecimal fineAmount = BigDecimal.ZERO;

    protected IssueRecord() {}
    public IssueRecord(Book book, LibraryMember user, LocalDate issueDate, LocalDate dueDate) {
        this.book = book; this.user = user; this.issueDate = issueDate; this.dueDate = dueDate;
    }
    public Long getId() { return id; }
    public Book getBook() { return book; }
    public LibraryMember getUser() { return user; }
    public LocalDate getIssueDate() { return issueDate; }
    public LocalDate getDueDate() { return dueDate; }
    public LocalDate getReturnDate() { return returnDate; }
    public BigDecimal getFineAmount() { return fineAmount; }
    public boolean isReturned() { return returnDate != null; }
    public void completeReturn(LocalDate date, BigDecimal fine) {
        if (isReturned()) throw new IllegalStateException("This issue record has already been returned.");
        this.returnDate = date; this.fineAmount = fine;
    }
}
