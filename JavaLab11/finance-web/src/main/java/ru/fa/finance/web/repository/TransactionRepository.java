package ru.fa.finance.web.repository;

import java.util.UUID;
import ru.fa.finance.model.Transaction;
import ru.fa.finance.repository.Repository;

public interface TransactionRepository extends Repository<Transaction, UUID> {}
