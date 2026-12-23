package ru.fa.finance.web.service;

import java.math.BigDecimal;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import ru.fa.finance.model.ExpenseTransaction;
import ru.fa.finance.model.Transaction;
import ru.fa.finance.service.StreamTransactionAnalytics;
import ru.fa.finance.service.TransactionCalculator;
import ru.fa.finance.web.dto.ReportSummary;
import ru.fa.finance.web.dto.TransactionRequest;
import ru.fa.finance.web.event.TransactionListener;
import ru.fa.finance.web.repository.TransactionRepository;

@Service
public class TransactionService {
    private final TransactionRepository repository;
    private final List<TransactionListener> listeners;
    private final DailyExpenseLimit expenseLimit;
    private final StreamTransactionAnalytics analytics = new StreamTransactionAnalytics();
    private final TransactionCalculator calculator = new TransactionCalculator();

    public TransactionService(TransactionRepository repository) {
        this(repository, List.of());
    }

    public TransactionService(TransactionRepository repository, List<TransactionListener> listeners) {
        this(repository, listeners, new BigDecimal("3000.00"));
    }

    @Autowired
    public TransactionService(TransactionRepository repository, List<TransactionListener> listeners,
                              @Value("${finance.daily-expense-limit:3000.00}") BigDecimal dailyExpenseLimit) {
        this.repository = repository;
        this.listeners = List.copyOf(listeners);
        this.expenseLimit = new DailyExpenseLimit(dailyExpenseLimit);
    }

    public synchronized Transaction create(TransactionRequest request) {
        Transaction transaction = request.toTransaction();
        if (transaction instanceof ExpenseTransaction expense) {
            expenseLimit.check(expense, repository.findAll());
        }
        repository.save(transaction);
        listeners.forEach(listener -> listener.onTransactionCreated(transaction));
        return transaction;
    }

    public List<Transaction> findAll() {
        return repository.findAll();
    }

    public Optional<Transaction> findById(UUID id) {
        return repository.findById(id);
    }

    public synchronized boolean deleteById(UUID id) {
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
