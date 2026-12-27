package com.library.dto;

import jakarta.validation.constraints.*;
import java.math.BigDecimal;
import java.time.LocalDate;

public final class ApiDtos {
    private ApiDtos() {}

    public record RegisterRequest(
        @NotBlank @Size(max=150) String name,
        @NotBlank @Email @Size(max=150) String email,
        @Size(max=25) String contact,
        @NotBlank @Size(min=8, max=72) String password
    ) {}
    public record LoginRequest(@NotBlank @Email String email, @NotBlank String password) {}
    public record AuthResponse(String token, String tokenType, String email, String role, Long memberId, String name) {}
    public record BookRequest(
        @NotBlank @Size(max=255) String title,
        @NotBlank @Size(max=150) String author,
        @Size(max=100) String category,
        @Min(1) @Max(100000) int totalCopies
    ) {}
    public record BookResponse(Long id, String title, String author, String category,
                               int totalCopies, int availableCopies, boolean active) {}
    public record MemberRequest(@NotBlank @Size(max=150) String name,
                                @NotBlank @Email @Size(max=150) String email,
                                @Size(max=25) String contact) {}
    public record MemberResponse(Long id, String name, String email, String contact, boolean active) {}
    public record IssueRequest(@NotNull @Positive Long bookId, @NotNull @Positive Long userId) {}
    public record ReturnResponse(Long issueId, LocalDate returnDate, BigDecimal fineAmount, long overdueDays) {}
    public record IssueResponse(Long id, Long bookId, String bookTitle, Long userId, String userName,
                                LocalDate issueDate, LocalDate dueDate, LocalDate returnDate,
                                BigDecimal fineAmount, boolean returned) {}
    public record FineResponse(Long issueId, String bookTitle, LocalDate dueDate,
                               long overdueDays, BigDecimal pendingFine) {}
    public record DashboardResponse(long books, long availableCopies, long members,
                                    long activeIssues, long returnedIssues, BigDecimal pendingFines) {}
    public record MessageResponse(String message) {}
}
