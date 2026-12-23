package ru.fa.finance.web.service;

import java.math.BigDecimal;
import java.time.LocalDate;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import ru.fa.finance.web.domain.TransactionKind;
import ru.fa.finance.web.dto.TransactionRequest;
import ru.fa.finance.web.repository.InMemoryTransactionRepository;

import static org.junit.jupiter.api.Assertions.*;

class DailyExpenseLimitTest {
    private static final LocalDate DATE = LocalDate.of(2026, 9, 13);
    private InMemoryTransactionRepository repository;
    private TransactionService service;

    @BeforeEach
    void setUp() {
        repository = new InMemoryTransactionRepository();
        service = new TransactionService(repository);
    }

    @Test
    void rejectsExpenseOverDailyLimitWithoutSavingIt() {
        service.create(expense("2500.00", DATE));

        assertThrows(IllegalArgumentException.class, () -> service.create(expense("500.01", DATE)));

        assertEquals(1, repository.findAll().size());
        assertEquals(new BigDecimal("2500.00"), service.summary().expenses());
    }

    @Test
    void acceptsExactLimitAndDoesNotCountIncomeOrExpensesFromAnotherDate() {
        service.create(expense("3000.00", DATE.minusDays(1)));
        service.create(new TransactionRequest(DATE, TransactionKind.INCOME,
                new BigDecimal("5000.00"), "SALARY", "Income"));
        service.create(expense("2500.00", DATE));

        var accepted = service.create(expense("500.00", DATE));

        assertEquals(new BigDecimal("500.00"), accepted.getAmount());
        assertEquals(4, repository.findAll().size());
    }

    @ParameterizedTest
    @ValueSource(strings = {"0", "-1"})
    void rejectsNonPositiveLimitAtConstruction(String amount) {
        var exception = assertThrows(IllegalArgumentException.class,
                () -> new TransactionService(repository, java.util.List.of(), new BigDecimal(amount)));

        assertEquals("Daily expense limit must be positive", exception.getMessage());
        assertTrue(repository.findAll().isEmpty());
    }

    private TransactionRequest expense(String amount, LocalDate date) {
        return new TransactionRequest(date, TransactionKind.EXPENSE, new BigDecimal(amount), "FOOD", "Lunch");
    }
}
