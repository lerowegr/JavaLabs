package ru.fa.finance.web.repository;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.UUID;
import org.junit.jupiter.api.Test;
import ru.fa.finance.model.Category;
import ru.fa.finance.model.ExpenseTransaction;

import static org.junit.jupiter.api.Assertions.*;

class TransactionRepositoryTest {
    @Test
    void savesAndDeletesAnExpenseById() {
        var repository = new InMemoryTransactionRepository();
        UUID id = UUID.randomUUID();
        var expense = new ExpenseTransaction(id, LocalDate.of(2026, 9, 13),
                new BigDecimal("100.00"), new Category("FOOD"), "Lunch");

        repository.save(expense);
        assertSame(expense, repository.findById(id).orElseThrow());

        assertTrue(repository.deleteById(id));
        assertTrue(repository.findById(id).isEmpty());
        assertFalse(repository.deleteById(id));
    }
}
