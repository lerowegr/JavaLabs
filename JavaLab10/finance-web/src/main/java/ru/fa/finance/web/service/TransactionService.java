package ru.fa.finance.web.service;

import java.math.BigDecimal;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;
import org.springframework.stereotype.Service;
import ru.fa.finance.model.Transaction;
import ru.fa.finance.service.StreamTransactionAnalytics;
import ru.fa.finance.service.TransactionCalculator;
import ru.fa.finance.web.dto.ReportSummary;
import ru.fa.finance.web.dto.TransactionRequest;
import ru.fa.finance.web.repository.TransactionRepository;

@Service
public class TransactionService {
    private final TransactionRepository repository;
    private final StreamTransactionAnalytics analytics = new StreamTransactionAnalytics();
    private final TransactionCalculator calculator = new TransactionCalculator();

    public TransactionService(TransactionRepository repository) {
        this.repository = repository;
    }

    public Transaction create(TransactionRequest request) {
        Transaction transaction = request.toTransaction();
        repository.save(transaction);
        return transaction;
    }

    public List<Transaction> findAll() {
        return repository.findAll();
    }

    public Optional<Transaction> findById(UUID id) {
        return repository.findById(id);
    }

    public boolean deleteById(UUID id) {
        return repository.deleteById(id);
    }

    public ReportSummary summary() {
        var transactions = repository.findAll();
        return new ReportSummary(transactions.size(), analytics.totalExpenses(transactions),
                calculator.calculateTotalImpact(transactions));
    }

    public Map<String, BigDecimal> byCategory() {
        Map<String, BigDecimal> result = new LinkedHashMap<>();
        analytics.totals(repository.findAll()).forEach((category, amount) -> result.put(category.getName(), amount));
        return result;
    }
}
