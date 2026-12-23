package ru.fa.finance.web.manual;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import ru.fa.finance.web.domain.TransactionKind;
import ru.fa.finance.web.dto.TransactionRequest;
import ru.fa.finance.web.event.*;
import ru.fa.finance.web.fee.*;
import ru.fa.finance.web.report.*;
import ru.fa.finance.web.repository.InMemoryTransactionRepository;
import ru.fa.finance.web.service.TransactionService;

public class PatternDemo {
    public static void main(String[] args) {
        var statistics = new StatisticsListener();
        var repository = new InMemoryTransactionRepository();
        var service = new TransactionService(repository,
                List.of(new AuditListener(), new LargeExpenseAlertListener(), statistics));
        var request = new TransactionRequest(LocalDate.of(2026, 9, 13), TransactionKind.EXPENSE,
                new BigDecimal("1250.50"), "EDUCATION", "Java course");
        var transaction = service.create(request);
        var before = new BeforePatterns();

        var plans = List.of("STANDARD", "STUDENT", "PREMIUM");
        List<FeeStrategy> strategies = List.of(
                new StandardFeeStrategy(), new StudentFeeStrategy(), new PremiumFeeStrategy());
        for (int i = 0; i < plans.size(); i++) {
            BigDecimal fee = new FeeService(strategies.get(i)).calculate(transaction);
            if (!fee.equals(before.calculateFee(transaction, plans.get(i)))) {
                throw new IllegalStateException("Fee changed for " + plans.get(i));
            }
            System.out.println(plans.get(i) + ": " + fee);
        }
        if (statistics.count() != 1 || repository.findById(transaction.getId()).isEmpty()) {
            throw new IllegalStateException("Saved transaction or observer notification is missing");
        }
        System.out.println("Statistics listener: " + statistics.count());

        var formats = List.of("CSV", "JSON", "TEXT");
        var generators = List.of(new CsvReportGenerator(), new JsonReportGenerator(), new TextReportGenerator());
        for (int i = 0; i < formats.size(); i++) {
            String result = generators.get(i).generate(service.findAll());
            if (!result.equals(before.export(service.findAll(), formats.get(i)))) {
                throw new IllegalStateException("Format changed: " + formats.get(i));
            }
            System.out.println(formats.get(i) + ":\n" + result);
        }

        boolean sameInstance = ReportSettings.INSTANCE == ReportSettings.valueOf("INSTANCE");
        if (!sameInstance) {
            throw new IllegalStateException("Second singleton instance");
        }
        System.out.println("Same settings instance: " + sameInstance);
    }
}
