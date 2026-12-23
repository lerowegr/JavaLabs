package ru.fa.finance.web.event;

import java.math.BigDecimal;
import org.springframework.stereotype.Component;
import ru.fa.finance.model.ExpenseTransaction;
import ru.fa.finance.model.Transaction;
import ru.fa.finance.web.report.ReportSettings;

@Component
public class LargeExpenseAlertListener implements TransactionListener {
    private static final System.Logger LOGGER = System.getLogger(LargeExpenseAlertListener.class.getName());

    @Override
    public void onTransactionCreated(Transaction transaction) {
        BigDecimal threshold = ReportSettings.INSTANCE.largeExpenseThreshold();
        if (transaction instanceof ExpenseTransaction && transaction.getAmount().compareTo(threshold) >= 0) {
            LOGGER.log(System.Logger.Level.WARNING, "Large expense: {0}", transaction.getAmount());
        }
    }
}
