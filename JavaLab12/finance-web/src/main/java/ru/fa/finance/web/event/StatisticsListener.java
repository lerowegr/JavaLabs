package ru.fa.finance.web.event;

import java.util.concurrent.atomic.AtomicInteger;
import org.springframework.stereotype.Component;
import ru.fa.finance.model.Transaction;

@Component
public class StatisticsListener implements TransactionListener {
    private final AtomicInteger count = new AtomicInteger();

    @Override
    public void onTransactionCreated(Transaction transaction) {
        count.incrementAndGet();
    }

    public int count() {
        return count.get();
    }
}
