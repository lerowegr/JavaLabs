package ru.fa.finance.web.manual;

import ru.fa.finance.web.repository.InMemoryTransactionRepository;
import ru.fa.finance.web.repository.TransactionRepository;
import ru.fa.finance.web.service.TransactionService;

public class FinanceApplication {
    public static void main(String[] args) {
        TransactionRepository repository = new InMemoryTransactionRepository();
        TransactionService service = new TransactionService(repository);
        ConsoleController controller = new ConsoleController(service);
        controller.run();
    }
}
