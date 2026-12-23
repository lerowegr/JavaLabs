package ru.fa.finance.web.service;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Optional;
import java.util.UUID;
import org.junit.jupiter.api.Test;
import ru.fa.finance.model.Category;
import ru.fa.finance.model.ExpenseTransaction;
import ru.fa.finance.web.repository.TransactionRepository;

import static org.junit.jupiter.api.Assertions.assertSame;
import static org.mockito.Mockito.*;

class TransactionServiceTest {
    @Test
    void returnsRepositoryResultAndLooksUpTheRequestedId() {
        var repository = mock(TransactionRepository.class);
        UUID id = UUID.randomUUID();
        var expense = new ExpenseTransaction(id, LocalDate.of(2026, 9, 13),
                new BigDecimal("100.00"), new Category("FOOD"), "Lunch");
        when(repository.findById(id)).thenReturn(Optional.of(expense));

        var result = new TransactionService(repository).findById(id);

        assertSame(expense, result.orElseThrow());
        verify(repository).findById(id);
        verifyNoMoreInteractions(repository);
    }
}
