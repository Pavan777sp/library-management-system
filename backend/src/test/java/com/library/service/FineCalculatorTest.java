package com.library.service;

import org.junit.jupiter.api.Test;
import java.math.BigDecimal;
import java.time.LocalDate;
import static org.junit.jupiter.api.Assertions.*;

class FineCalculatorTest {
    private final FineCalculator calculator = new FineCalculator();

    @Test void dueDateIsFourteenDaysAfterIssueDate() {
        assertEquals(LocalDate.of(2026, 1, 15), calculator.dueDate(LocalDate.of(2026, 1, 1)));
    }
    @Test void noFineWhenReturnedOnDueDate() {
        assertEquals(new BigDecimal("0.00"),
            calculator.calculate(LocalDate.of(2026, 1, 15), LocalDate.of(2026, 1, 15)));
    }
    @Test void fineIsFiveRupeesPerOverdueDay() {
        assertEquals(new BigDecimal("20.00"),
            calculator.calculate(LocalDate.of(2026, 1, 15), LocalDate.of(2026, 1, 19)));
    }
}
