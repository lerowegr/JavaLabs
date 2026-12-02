package ru.fa.finance.app;

import ru.fa.finance.exception.InsufficientFundsException;
import ru.fa.finance.exception.InvalidTransactionException;
import ru.fa.finance.model.Wallet;
import ru.fa.finance.service.WalletService;

import java.math.BigDecimal;
import java.util.Scanner;
import java.util.logging.Level;
import java.util.logging.Logger;

public class ExceptionDemoApp {

    private static final Logger LOGGER =
            Logger.getLogger(
                    ExceptionDemoApp.class.getName()
            );

    public static void main(String[] args) {

        WalletService walletService =
                new WalletService();

        Wallet mainWallet = new Wallet(
                "Основной",
                new BigDecimal("10000.00")
        );

        Wallet savingsWallet = new Wallet(
                "Накопления",
                new BigDecimal("5000.00")
        );

        walletService.registerWallet(mainWallet);
        walletService.registerWallet(savingsWallet);

        Scanner scanner = new Scanner(System.in);

        System.out.println(
                "=== Переводы между кошельками ==="
        );

        System.out.println(
                "Для завершения введите exit."
        );

        while (true) {

            System.out.println();

            System.out.print(
                    "Исходный кошелёк: "
            );

            String source =
                    scanner.nextLine().trim();

            if ("exit".equalsIgnoreCase(source)) {
                break;
            }

            System.out.print(
                    "Целевой кошелёк: "
            );

            String target =
                    scanner.nextLine().trim();

            System.out.print(
                    "Сумма перевода: "
            );

            String input =
                    scanner.nextLine().trim();

            try {
                BigDecimal amount =
                        parseAmount(input);

                walletService.transfer(
                        source,
                        target,
                        amount
                );

                System.out.println(
                        "Перевод успешно выполнен."
                );

                System.out.println(
                        "Основной: "
                                + mainWallet.getBalance()
                );

                System.out.println(
                        "Накопления: "
                                + savingsWallet.getBalance()
                );

            } catch (InsufficientFundsException e) {

                LOGGER.log(
                        Level.WARNING,
                        "Недостаточно средств для перевода",
                        e
                );

                System.out.println(
                        "Ошибка: недостаточно средств."
                );

            } catch (InvalidTransactionException e) {

                LOGGER.log(
                        Level.WARNING,
                        "Некорректная операция",
                        e
                );

                System.out.println(
                        "Ошибка операции: "
                                + e.getMessage()
                );
            }
        }

        scanner.close();

        System.out.println();
        System.out.println(
                "Работа приложения завершена."
        );
    }

    private static BigDecimal parseAmount(
            String input
    ) {
        try {
            return new BigDecimal(input);

        } catch (NumberFormatException e) {

            throw new InvalidTransactionException(
                    "Некорректный формат суммы: "
                            + input,
                    e
            );
        }
    }
}