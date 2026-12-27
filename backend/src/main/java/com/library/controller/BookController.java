package com.library.controller;
import com.library.dto.ApiDtos.*;
import com.library.service.BookService;
import jakarta.validation.Valid;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/api/books")
public class BookController {
    private final BookService service;
    public BookController(BookService service) { this.service = service; }
    @GetMapping public List<BookResponse> list(@RequestParam(required=false) String keyword) { return service.list(keyword); }
    @GetMapping("/{id}") public BookResponse get(@PathVariable Long id) { return service.get(id); }
    @PostMapping @PreAuthorize("hasRole('ADMIN')") public BookResponse create(@Valid @RequestBody BookRequest r) { return service.create(r); }
    @PutMapping("/{id}") @PreAuthorize("hasRole('ADMIN')") public BookResponse update(@PathVariable Long id, @Valid @RequestBody BookRequest r) { return service.update(id, r); }
    @DeleteMapping("/{id}") @PreAuthorize("hasRole('ADMIN')") public MessageResponse delete(@PathVariable Long id) {
        service.delete(id); return new MessageResponse("Book deactivated successfully.");
    }
}
