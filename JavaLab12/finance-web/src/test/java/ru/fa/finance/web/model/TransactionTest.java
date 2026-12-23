package ru.fa.finance.web.model;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.UUID;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import ru.fa.finance.model.Category;
import ru.fa.finance.model.ExpenseTransaction;
import ru.fa.finance.model.Transaction;
import ru.fa.finance.service.StreamTransactionAnalytics;

import static org.junit.jupiter.api.Assertions.*;

class TransactionTest {
    private static final LocalDate DATE = LocalDate.of(2026, 9, 13);

    @ParameterizedTest
    @CsvSource({"0,false", "-1,false", "0.01,true", "1000,true"})
    void validatesPositiveAmount(String amount, boolean valid) {
        UUID id = UUID.randomUUID();
        if (valid) {
            assertEquals(new BigDecimal(amount), expense(id, amount).getAmount());
        } else {
            assertThrows(IllegalArgumentException.class, () -> expense(id, amount));
        }
    }

    @Test
    void equalityAndHashCodeAreBasedOnUuid() {
        UUID id = UUID.randomUUID();
        Transaction first = expense(id, "10.00");
        Transaction sameId = expense(id, "20.00");

        assertEquals(first, sameId);
        assertEquals(first.hashCode(), sameId.hashCode());
        assertNotEquals(first, expense(UUID.randomUUID(), "10.00"));
    }

    @Test
    void sortsDescendingWithoutChangingSourceOrder() {
        Transaction small = expense(UUID.randomUUID(), "10.00");
        Transaction middle = expense(UUID.randomUUID(), "35.00");
        Transaction large = expense(UUID.randomUUID(), "100.00");
        var source = new java.util.ArrayList<>(List.of(small, large, middle));

        assertEquals(List.of(large, middle, small),
                new StreamTransactionAnalytics().sortByAmountDescending(source));
        assertEquals(List.of(small, large, middle), source);
    }

    private Transaction expense(UUID id, String amount) {
        return new ExpenseTransaction(id, DATE, new BigDecimal(amount), new Category("FOOD"), "Lunch");
    }
}
