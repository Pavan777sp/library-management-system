package com.library.service;

import com.library.dto.ApiDtos.*;
import com.library.entity.*;
import com.library.exception.*;
import com.library.repository.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

@Service
public class LibraryService {
    private final BookRepository books;
    private final LibraryMemberRepository members;
    private final IssueRecordRepository issues;
    private final FineCalculator fineCalculator;

    public LibraryService(BookRepository books, LibraryMemberRepository members,
                          IssueRecordRepository issues, FineCalculator fineCalculator) {
        this.books = books; this.members = members; this.issues = issues; this.fineCalculator = fineCalculator;
    }
    @Transactional
    public IssueResponse issue(IssueRequest request) {
        Book book = books.findByIdForUpdate(request.bookId())
            .filter(Book::isActive).orElseThrow(() -> new NotFoundException("Book not found: " + request.bookId()));
        LibraryMember user = members.findById(request.userId())
            .filter(LibraryMember::isActive).orElseThrow(() -> new NotFoundException("Member not found: " + request.userId()));
        book.issueOne();
        LocalDate today = LocalDate.now();
        IssueRecord record = issues.save(new IssueRecord(book, user, today, fineCalculator.dueDate(today)));
        return map(record);
    }
    @Transactional
    public ReturnResponse returnBook(Long issueId) {
        IssueRecord record = issues.findById(issueId).orElseThrow(() -> new NotFoundException("Issue record not found: " + issueId));
        if (record.isReturned()) throw new ConflictException("This issue record has already been returned.");
        Book book = books.findByIdForUpdate(record.getBook().getId())
            .orElseThrow(() -> new NotFoundException("Book not found."));
        LocalDate today = LocalDate.now();
        BigDecimal fine = fineCalculator.calculate(record.getDueDate(), today);
        record.completeReturn(today, fine);
        book.returnOne();
        return new ReturnResponse(record.getId(), today, fine, fineCalculator.overdueDays(record.getDueDate(), today));
    }
    @Transactional(readOnly = true)
    public List<IssueResponse> all() { return issues.findAllByOrderByIssueDateDesc().stream().map(this::map).toList(); }
    @Transactional(readOnly = true)
    public List<IssueResponse> forUser(Long userId) {
        if (!members.existsById(userId)) throw new NotFoundException("Member not found: " + userId);
        return issues.findByUserIdOrderByIssueDateDesc(userId).stream().map(this::map).toList();
    }
    @Transactional(readOnly = true)
    public List<FineResponse> fines(Long userId) {
        if (!members.existsById(userId)) throw new NotFoundException("Member not found: " + userId);
        LocalDate today = LocalDate.now();
        return issues.findByUserIdAndReturnDateIsNull(userId).stream()
            .map(i -> {
                long days = fineCalculator.overdueDays(i.getDueDate(), today);
                return new FineResponse(i.getId(), i.getBook().getTitle(), i.getDueDate(),
                    days, fineCalculator.currentFine(i.getDueDate(), today));
            }).toList();
    }
    @Transactional(readOnly = true)
    public DashboardResponse dashboard() {
        List<Book> allBooks = books.findAll().stream().filter(Book::isActive).toList();
        List<IssueRecord> allIssues = issues.findAll();
        BigDecimal pending = allIssues.stream().filter(i -> !i.isReturned())
            .map(i -> fineCalculator.currentFine(i.getDueDate(), LocalDate.now()))
            .reduce(BigDecimal.ZERO, BigDecimal::add);
        return new DashboardResponse(allBooks.size(),
            allBooks.stream().mapToLong(Book::getAvailableCopies).sum(),
            members.findByActiveTrue().size(),
            allIssues.stream().filter(i -> !i.isReturned()).count(),
            allIssues.stream().filter(IssueRecord::isReturned).count(), pending);
    }
    private IssueResponse map(IssueRecord i) {
        return new IssueResponse(i.getId(), i.getBook().getId(), i.getBook().getTitle(),
            i.getUser().getId(), i.getUser().getName(), i.getIssueDate(), i.getDueDate(),
            i.getReturnDate(), i.getFineAmount(), i.isReturned());
    }
}
