package ru.fa.finance.web.event;

import ru.fa.finance.model.Transaction;

public interface TransactionListener {
    void onTransactionCreated(Transaction transaction);
}
