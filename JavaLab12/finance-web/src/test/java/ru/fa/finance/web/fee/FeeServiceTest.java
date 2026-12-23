package ru.fa.finance.web.fee;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.UUID;
import java.util.stream.Stream;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import ru.fa.finance.model.Category;
import ru.fa.finance.model.ExpenseTransaction;

import static org.junit.jupiter.api.Assertions.assertEquals;

class FeeServiceTest {
    @ParameterizedTest
    @MethodSource("plans")
    void calculatesFeeWithSelectedStrategy(FeeStrategy strategy, String expected) {
        var transaction = new ExpenseTransaction(UUID.randomUUID(), LocalDate.of(2026, 9, 13),
                new BigDecimal("1250.50"), new Category("EDUCATION"), "Java course");

        assertEquals(new BigDecimal(expected), new FeeService(strategy).calculate(transaction));
    }

    static Stream<Arguments> plans() {
        return Stream.of(Arguments.of(new StandardFeeStrategy(), "12.51"),
                Arguments.of(new StudentFeeStrategy(), "6.25"),
                Arguments.of(new PremiumFeeStrategy(), "3.13"));
    }
}
