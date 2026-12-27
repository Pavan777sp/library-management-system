package com.library.service;

import com.library.dto.ApiDtos.*;
import com.library.entity.Book;
import com.library.exception.*;
import com.library.repository.BookRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.List;

@Service
public class BookService {
    private final BookRepository books;
    public BookService(BookRepository books) { this.books = books; }

    @Transactional(readOnly = true)
    public List<BookResponse> list(String keyword) {
        String q = keyword == null || keyword.isBlank() ? null : keyword.trim();
        return books.search(q).stream().map(this::toResponse).toList();
    }
    @Transactional(readOnly = true)
    public BookResponse get(Long id) { return toResponse(find(id)); }
    @Transactional
    public BookResponse create(BookRequest r) {
        return toResponse(books.save(new Book(r.title().trim(), r.author().trim(), r.category(), r.totalCopies())));
    }
    @Transactional
    public BookResponse update(Long id, BookRequest r) {
        Book b = find(id);
        b.update(r.title().trim(), r.author().trim(), r.category(), r.totalCopies());
        return toResponse(b);
    }
    @Transactional
    public void delete(Long id) {
        Book b = find(id);
        if (books.existsById(id) && b.getAvailableCopies() != b.getTotalCopies())
            throw new ConflictException("Cannot deactivate a book while copies are issued.");
        b.deactivate();
    }
    private Book find(Long id) { return books.findById(id).filter(Book::isActive).orElseThrow(() -> new NotFoundException("Book not found: " + id)); }
    public BookResponse toResponse(Book b) {
        return new BookResponse(b.getId(), b.getTitle(), b.getAuthor(), b.getCategory(),
            b.getTotalCopies(), b.getAvailableCopies(), b.isActive());
    }
}
