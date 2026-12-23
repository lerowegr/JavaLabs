package ru.fa.finance.web.repository.jpa;

import java.util.List;
import java.util.Optional;
import java.util.UUID;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;
import ru.fa.finance.model.Transaction;
import ru.fa.finance.web.repository.TransactionRepository;

@Repository
@Profile("jpa")
public class JpaTransactionRepository implements TransactionRepository {
    private final TransactionJpaRepository storage;

    public JpaTransactionRepository(TransactionJpaRepository storage) {
        this.storage = storage;
    }

    @Override
    public void save(Transaction transaction) {
        storage.save(new TransactionEntity(transaction));
    }

    @Override
    public Optional<Transaction> findById(UUID id) {
        return storage.findById(id).map(TransactionEntity::toDomain);
    }

    @Override
    public List<Transaction> findAll() {
        return storage.findAll().stream().map(TransactionEntity::toDomain).toList();
    }

    @Override
    @Transactional
    public boolean deleteById(UUID id) {
        return storage.removeById(id) == 1;
    }
}
