package com.library.controller;
import com.library.dto.ApiDtos.DashboardResponse;
import com.library.service.LibraryService;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/dashboard")
@PreAuthorize("hasRole('ADMIN')")
public class DashboardController {
    private final LibraryService service;
    public DashboardController(LibraryService service) { this.service = service; }
    @GetMapping public DashboardResponse dashboard() { return service.dashboard(); }
}
