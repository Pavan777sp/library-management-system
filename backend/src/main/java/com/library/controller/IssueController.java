package com.library.controller;
import com.library.dto.ApiDtos.*;
import com.library.service.LibraryService;
import jakarta.validation.Valid;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/api/issues")
public class IssueController {
    private final LibraryService service;
    public IssueController(LibraryService service) { this.service = service; }
    @PostMapping @PreAuthorize("hasRole('ADMIN')") public IssueResponse issue(@Valid @RequestBody IssueRequest r) { return service.issue(r); }
    @PutMapping("/{id}/return") @PreAuthorize("hasRole('ADMIN')") public ReturnResponse returnBook(@PathVariable Long id) { return service.returnBook(id); }
    @GetMapping @PreAuthorize("hasRole('ADMIN')") public List<IssueResponse> all() { return service.all(); }
}
