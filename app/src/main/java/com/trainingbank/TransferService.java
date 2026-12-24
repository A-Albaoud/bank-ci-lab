package com.trainingbank;

import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.List;

/** The funds transfer rules. */
@Service
public class TransferService {
    static final BigDecimal TRANSFER_LIMIT = new BigDecimal("20000.00");

    private final BankStore store;

    public TransferService(BankStore store) {
        this.store = store;
    }

    public Transfer transfer(String username, String fromId, String toId, BigDecimal amount) {
        if (amount == null || amount.signum() <= 0) {
            throw new BankException(400, "INVALID_AMOUNT", "Amount must be greater than zero");
        }
        if (amount.stripTrailingZeros().scale() > 2) {
            throw new BankException(400, "INVALID_AMOUNT", "Amount can have at most two decimals");
        }
        if (amount.compareTo(TRANSFER_LIMIT) > 0) {
            throw new BankException(422, "LIMIT_EXCEEDED", "Amount is above the SAR 20,000 transfer limit");
        }
        if (fromId == null || fromId.equals(toId)) {
            throw new BankException(400, "SAME_ACCOUNT", "Choose two different accounts");
        }

        synchronized (store) {
            Account from = store.account(fromId);
            Account to = store.account(toId);
            if (from == null || to == null) {
                throw new BankException(404, "ACCOUNT_NOT_FOUND", "Account not found");
            }
            if (!from.getOwner().equals(username)) {
                throw new BankException(403, "NOT_YOUR_ACCOUNT", "You can only transfer from your own account");
            }

            // LAB OBJECTIVE 4: change "< 0" to "< -1" on the next line to introduce the deliberate failure.
            if (from.getBalance().compareTo(amount) < -1) {
                throw new BankException(422, "INSUFFICIENT_FUNDS", "Insufficient funds");
            }

            from.debit(amount);
            to.credit(amount);
            String reference = String.format("TRX-%06d", store.transfers().size() + 1);
            Transfer transfer = new Transfer(reference, fromId, toId, amount);
            store.transfers().add(transfer);
            return transfer;
        }
    }

    /** Transfers that touch one of this customer's accounts. */
    public List<Transfer> history(String username) {
        synchronized (store) {
            List<String> own = store.accountsOf(username).stream().map(Account::getId).toList();
            return store.transfers().stream()
                    .filter(t -> own.contains(t.fromAccount()) || own.contains(t.toAccount()))
                    .toList();
        }
    }
}
