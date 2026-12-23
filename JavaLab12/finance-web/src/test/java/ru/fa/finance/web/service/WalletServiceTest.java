package ru.fa.finance.web.service;

import java.math.BigDecimal;
import java.time.LocalDate;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import ru.fa.finance.exception.InsufficientFundsException;
import ru.fa.finance.model.Wallet;
import ru.fa.finance.service.WalletService;

import static org.junit.jupiter.api.Assertions.*;

class WalletServiceTest {
    private static final String DATE = LocalDate.of(2026, 9, 13).toString();
    private WalletService service;
    private Wallet source;
    private Wallet target;

    @BeforeEach
    void setUp() {
        service = new WalletService();
        source = new Wallet("Source", new BigDecimal("100.00"));
        target = new Wallet("Target", new BigDecimal("25.00"));
        service.registerWallet(source);
        service.registerWallet(target);
    }

    @Test
    void transfersMoneyBetweenWallets() throws InsufficientFundsException {
        service.transfer("Source", "Target", new BigDecimal("40.00"), DATE);

        assertEquals(new BigDecimal("60.00"), source.getBalance());
        assertEquals(new BigDecimal("65.00"), target.getBalance());
    }

    @Test
    void canTransferExactBalance() throws InsufficientFundsException {
        service.transfer("Source", "Target", new BigDecimal("100.00"), DATE);

        assertEquals(new BigDecimal("0.00"), source.getBalance());
        assertEquals(new BigDecimal("125.00"), target.getBalance());
    }

    @Test
    void insufficientFundsLeaveBothBalancesUnchanged() {
        assertThrows(InsufficientFundsException.class,
                () -> service.transfer("Source", "Target", new BigDecimal("100.01"), DATE));

        assertEquals(new BigDecimal("100.00"), source.getBalance());
        assertEquals(new BigDecimal("25.00"), target.getBalance());
    }
}
