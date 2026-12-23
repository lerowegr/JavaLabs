package ru.fa.finance.web.manual;

import java.math.BigDecimal;
import java.time.LocalDate;
import ru.fa.finance.web.domain.TransactionKind;
import ru.fa.finance.web.dto.TransactionRequest;
import ru.fa.finance.web.service.TransactionService;

public class ConsoleController {
    private final TransactionService service;

    public ConsoleController(TransactionService service) {
        this.service = service;
    }

    public void run() {
        var request = new TransactionRequest(LocalDate.of(2026, 9, 13),
                TransactionKind.EXPENSE, new BigDecimal("1250.50"), "EDUCATION", "Java course");
        service.create(request);
        System.out.println("Transactions: " + service.findAll().size());
        System.out.println("Expenses: " + service.summary().expenses());
    }
}
