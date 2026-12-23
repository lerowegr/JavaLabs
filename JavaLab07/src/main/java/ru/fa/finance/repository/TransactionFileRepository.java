
package ru.fa.finance.repository;

import ru.fa.finance.model.Transaction;

import java.io.IOException;
import java.nio.file.Path;
import java.util.List;

public interface TransactionFileRepository {

    List<Transaction> load(Path path) throws IOException;

    void save(
            Path path,
            List<Transaction> transactions
    ) throws IOException;
}
