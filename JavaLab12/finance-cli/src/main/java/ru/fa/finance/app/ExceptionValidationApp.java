package ru.fa.finance.app;

import ru.fa.finance.exception.InsufficientFundsException;
import ru.fa.finance.exception.InvalidTransactionException;
import ru.fa.finance.model.BadTransaction;
import ru.fa.finance.model.Wallet;
import ru.fa.finance.service.WalletService;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.UUID;
import java.util.logging.Level;
import java.util.logging.Logger;

public class ExceptionValidationApp {

    private static final Logger LOGGER =
            Logger.getLogger(ExceptionValidationApp.class.getName());

    private static int passedTests = 0;

    public static void main(String[] args)
            throws InsufficientFundsException {

        WalletService service = new WalletService();

        Wallet mainWallet = new Wallet(
                "Основной",
                new BigDecimal("10000.00")
        );

        Wallet savingsWallet = new Wallet(
                "Накопления",
                new BigDecimal("5000.00")
        );

        service.registerWallet(mainWallet);
        service.registerWallet(savingsWallet);

        System.out.println("=== Проверка ЛР №4 ===");

        // 1. Успешный перевод

        service.transfer(
                "Основной",
                "Накопления",
                new BigDecimal("1000.00")
        );

        check(
                mainWallet.getBalance().compareTo(
                        new BigDecimal("9000.00")
                ) == 0,
                "Успешный перевод"
        );

        // 2. Недостаточно средств

        boolean insufficientCaught = false;

        try {
            service.transfer(
                    "Основной",
                    "Накопления",
                    new BigDecimal("50000.00")
            );

        } catch (InsufficientFundsException e) {
            insufficientCaught = true;
        }

        check(
                insufficientCaught,
                "InsufficientFundsException"
        );

        // 3. Отрицательная сумма

        checkInvalid(
                service,
                "Отрицательная сумма",
                "Основной",
                "Накопления",
                new BigDecimal("-100.00"),
                "2026-10-01"
        );

        // 4. Значение null

        checkInvalid(
                service,
                "Сумма null",
                "Основной",
                "Накопления",
                null,
                "2026-10-01"
        );

        // 5. Неизвестный кошелёк

        checkInvalid(
                service,
                "Неизвестный кошелёк",
                "Неизвестный",
                "Накопления",
                new BigDecimal("100.00"),
                "2026-10-01"
        );

        // 6. Некорректная дата

        boolean invalidDateCaught = false;
        boolean causeSaved = false;

        try {
            service.transfer(
                    "Основной",
                    "Накопления",
                    new BigDecimal("100.00"),
                    "2026-02-31"
            );

        } catch (InvalidTransactionException e) {

            invalidDateCaught = true;

            causeSaved =
                    e.getCause() instanceof DateTimeParseException;
        }

        check(
                invalidDateCaught,
                "Обработка некорректной даты"
        );

        check(
                causeSaved,
                "Сохранение причины ошибки даты"
        );

        // 7. Дата в будущем

        checkInvalid(
                service,
                "Дата в будущем",
                "Основной",
                "Накопления",
                new BigDecimal("100.00"),
                "2999-01-01"
        );

        // 8. Неожиданная внутренняя ошибка

        boolean internalErrorCaught = false;

        try {
            BadTransaction badTransaction = new BadTransaction(
                    UUID.randomUUID(),
                    LocalDate.now(),
                    new BigDecimal("100.00")
            );

            badTransaction.balanceImpact();

        } catch (RuntimeException e) {

            internalErrorCaught = true;

            LOGGER.log(
                    Level.SEVERE,
                    "Неожиданная внутренняя ошибка (тест)",
                    e
            );

            System.out.println(
                    "Внутренняя ошибка обработана приложением."
            );
        }

        check(
                internalErrorCaught,
                "Обработка внутренней ошибки"
        );

        // 9. Сохранение балансов

        boolean balancesUnchanged =
                mainWallet.getBalance().compareTo(
                        new BigDecimal("9000.00")
                ) == 0
                        &&
                        savingsWallet.getBalance().compareTo(
                                new BigDecimal("6000.00")
                        ) == 0;

        check(
                balancesUnchanged,
                "Балансы после ошибок не изменились"
        );

        System.out.println();
        System.out.println("=== Итоги ===");

        System.out.println(
                "Успешно пройдено проверок: " + passedTests
        );

        System.out.println(
                "Основной: " + mainWallet.getBalance()
        );

        System.out.println(
                "Накопления: " + savingsWallet.getBalance()
        );

        System.out.println(
                "Все проверки успешно завершены."
        );
    }

    private static void checkInvalid(
            WalletService service,
            String description,
            String source,
            String target,
            BigDecimal amount,
            String date
    ) throws InsufficientFundsException {

        boolean caught = false;

        try {
            service.transfer(
                    source,
                    target,
                    amount,
                    date
            );

        } catch (InvalidTransactionException e) {
            caught = true;
        }

        check(caught, description);
    }

    private static void check(
            boolean condition,
            String description
    ) {
        if (!condition) {
            throw new AssertionError(
                    "Проверка не пройдена: " + description
            );
        }

        passedTests++;

        System.out.println(
                "[OK] " + description
        );
    }
}