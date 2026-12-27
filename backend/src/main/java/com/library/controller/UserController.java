package com.library.controller;
import com.library.dto.ApiDtos.*;
import com.library.service.UserService;
import jakarta.validation.Valid;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/api/users")
@PreAuthorize("hasRole('ADMIN')")
public class UserController {
    private final UserService service;
    public UserController(UserService service) { this.service = service; }
    @GetMapping public List<MemberResponse> list() { return service.list(); }
    @GetMapping("/{id}") public MemberResponse get(@PathVariable Long id) { return service.get(id); }
    @PostMapping public MemberResponse create(@Valid @RequestBody MemberRequest r) { return service.create(r); }
    @PutMapping("/{id}") public MemberResponse update(@PathVariable Long id, @Valid @RequestBody MemberRequest r) { return service.update(id, r); }
    @DeleteMapping("/{id}") public MessageResponse delete(@PathVariable Long id) { service.deactivate(id); return new MessageResponse("Member deactivated."); }
}
