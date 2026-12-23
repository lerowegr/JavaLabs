package ru.fa.finance.web.repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Repository;
import ru.fa.finance.model.Transaction;

@Repository
@Profile("!jpa")
public class InMemoryTransactionRepository implements TransactionRepository {
    private final ru.fa.finance.repository.TransactionRepository storage =
            new ru.fa.finance.repository.TransactionRepository();

    @Override
    public synchronized void save(Transaction transaction) {
        storage.save(transaction);
    }

    @Override
    public synchronized Optional<Transaction> findById(UUID id) {
        return storage.findById(id);
    }

    @Override
    public synchronized List<Transaction> findAll() {
        return storage.findAll();
    }

    @Override
    public synchronized boolean deleteById(UUID id) {
        return storage.deleteById(id);
    }
}
