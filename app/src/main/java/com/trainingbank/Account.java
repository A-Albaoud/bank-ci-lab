package com.trainingbank;

import java.math.BigDecimal;

/** One bank account. The IBAN is already masked before it reaches the app. */
public class Account {
    private final String id;
    private final String owner;
    private final String maskedIban;
    private BigDecimal balance;

    public Account(String id, String owner, String maskedIban, BigDecimal balance) {
        this.id = id;
        this.owner = owner;
        this.maskedIban = maskedIban;
        this.balance = balance;
    }

    public String getId() { return id; }
    public String getOwner() { return owner; }
    public String getMaskedIban() { return maskedIban; }
    public BigDecimal getBalance() { return balance; }

    void debit(BigDecimal amount) { balance = balance.subtract(amount); }
    void credit(BigDecimal amount) { balance = balance.add(amount); }
}
