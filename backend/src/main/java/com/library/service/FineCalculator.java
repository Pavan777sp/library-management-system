package com.library.service;

import org.springframework.stereotype.Component;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;

@Component
public class FineCalculator {
    public static final int BORROWING_DAYS = 14;
    public static final BigDecimal FINE_PER_DAY = new BigDecimal("5.00");
    public LocalDate dueDate(LocalDate issueDate) { return issueDate.plusDays(BORROWING_DAYS); }
    public long overdueDays(LocalDate dueDate, LocalDate returnDate) {
        return Math.max(0, ChronoUnit.DAYS.between(dueDate, returnDate));
    }
    public BigDecimal calculate(LocalDate dueDate, LocalDate returnDate) {
        return FINE_PER_DAY.multiply(BigDecimal.valueOf(overdueDays(dueDate, returnDate)));
    }
    public BigDecimal currentFine(LocalDate dueDate, LocalDate today) {
        return calculate(dueDate, today);
    }
}
