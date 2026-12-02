package ru.fa.finance.repository;

import ru.fa.finance.model.Transaction;

import java.util.UUID;

public class TransactionRepository
        extends InMemoryRepository<Transaction, UUID> {
}