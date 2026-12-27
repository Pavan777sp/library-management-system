package com.library.controller;
import com.library.dto.ApiDtos.*;
import com.library.service.LibraryService;
import com.library.repository.AccountRepository;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/api/users")
public class MemberSelfController {
    private final LibraryService service;
    private final AccountRepository accounts;
    public MemberSelfController(LibraryService service, AccountRepository accounts) {
        this.service = service; this.accounts = accounts;
    }
    @GetMapping("/{id}/issues")
    @PreAuthorize("hasAnyRole('ADMIN','USER')")
    public List<IssueResponse> history(@PathVariable Long id, Authentication auth) {
        verifyOwnerOrAdmin(id, auth); return service.forUser(id);
    }
    @GetMapping("/{id}/fines")
    @PreAuthorize("hasAnyRole('ADMIN','USER')")
    public List<FineResponse> fines(@PathVariable Long id, Authentication auth) {
        verifyOwnerOrAdmin(id, auth); return service.fines(id);
    }
    private void verifyOwnerOrAdmin(Long id, Authentication auth) {
        boolean admin = auth.getAuthorities().stream().anyMatch(a -> a.getAuthority().equals("ROLE_ADMIN"));
        if (admin) return;
        var account = accounts.findByEmailIgnoreCase(auth.getName()).orElseThrow();
        if (account.getMember() == null || !account.getMember().getId().equals(id))
            throw new AccessDeniedException("You can only view your own library records.");
    }
}
