package ru.fa.finance.web.controller;

import java.math.BigDecimal;
import java.util.Map;
import org.springframework.web.bind.annotation.*;
import ru.fa.finance.web.dto.ReportSummary;
import ru.fa.finance.web.service.TransactionService;

@RestController
@RequestMapping("/api/reports")
public class ReportController {
    private final TransactionService service;

    public ReportController(TransactionService service) {
        this.service = service;
    }

    @GetMapping("/summary")
    public ReportSummary summary() {
        return service.summary();
    }

    @GetMapping("/by-category")
    public Map<String, BigDecimal> byCategory() {
        return service.byCategory();
    }
}
