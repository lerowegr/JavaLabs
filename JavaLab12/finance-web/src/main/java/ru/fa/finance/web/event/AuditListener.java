package ru.fa.finance.web.event;

import org.springframework.stereotype.Component;
import ru.fa.finance.model.Transaction;

@Component
public class AuditListener implements TransactionListener {
    private static final System.Logger LOGGER = System.getLogger(AuditListener.class.getName());

    @Override
    public void onTransactionCreated(Transaction transaction) {
        LOGGER.log(System.Logger.Level.INFO, "Audit: transaction {0} created", transaction.getId());
    }
}
