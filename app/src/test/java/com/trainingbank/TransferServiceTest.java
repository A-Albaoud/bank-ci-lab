package com.trainingbank;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class TransferServiceTest {
    private BankStore store;
    private TransferService service;

    @BeforeEach
    void setUp() {
        store = new BankStore();
        store.reset();
        service = new TransferService(store);
    }

    @Test
    void validTransferMovesTheMoney() {
        Transfer t = service.transfer("customer1", "ACC-001", "ACC-002", new BigDecimal("1000.00"));
        assertEquals("TRX-000001", t.reference());
        assertEquals(new BigDecimal("4000.00"), store.account("ACC-001").getBalance());
        assertEquals(new BigDecimal("2000.00"), store.account("ACC-002").getBalance());
    }

    @Test
    void canTransferTheWholeBalance() {
        service.transfer("customer1", "ACC-001", "ACC-002", new BigDecimal("5000.00"));
        assertEquals(new BigDecimal("0.00"), store.account("ACC-001").getBalance());
    }

    @ParameterizedTest(name = "{0} -> {1}, SAR {2} is rejected with {3}")
    @CsvSource({
            "ACC-001, ACC-002, 0,        INVALID_AMOUNT",
            "ACC-001, ACC-002, -50,      INVALID_AMOUNT",
            "ACC-001, ACC-002, 10.555,   INVALID_AMOUNT",
            "ACC-001, ACC-002, 20000.01, LIMIT_EXCEEDED",
            "ACC-001, ACC-001, 10,       SAME_ACCOUNT",
            "ACC-001, ACC-999, 10,       ACCOUNT_NOT_FOUND",
            "ACC-003, ACC-001, 10,       NOT_YOUR_ACCOUNT",
            "ACC-001, ACC-002, 5000.01,  INSUFFICIENT_FUNDS"
    })
    void brokenRuleIsRejected(String from, String to, BigDecimal amount, String code) {
        BankException e = assertThrows(BankException.class, () -> service.transfer("customer1", from, to, amount));
        assertEquals(code, e.getCode());
    }

    @Test
    void rejectedTransferLeavesBalancesAlone() {
        assertThrows(BankException.class,
                () -> service.transfer("customer1", "ACC-002", "ACC-001", new BigDecimal("1000.01")));
        assertEquals(new BigDecimal("1000.00"), store.account("ACC-002").getBalance());
        assertEquals(new BigDecimal("5000.00"), store.account("ACC-001").getBalance());
    }

    @Test
    void historyShowsOnlyTransfersTheCustomerIsPartOf() {
        service.transfer("customer1", "ACC-001", "ACC-002", new BigDecimal("10"));
        service.transfer("customer1", "ACC-001", "ACC-003", new BigDecimal("20"));
        assertEquals(2, service.history("customer1").size());
        assertEquals(1, service.history("customer2").size());
    }
}
