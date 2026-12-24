package com.trainingbank;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api")
public class BankController {
    record LoginRequest(String username, String pin) {}
    record TransferRequest(String fromAccount, String toAccount, BigDecimal amount) {}

    private final BankStore store;
    private final TransferService transfers;
    private final SessionService sessions;

    public BankController(BankStore store, TransferService transfers, SessionService sessions) {
        this.store = store;
        this.transfers = transfers;
        this.sessions = sessions;
    }

    @GetMapping("/health")
    public Map<String, String> health() {
        return Map.of("status", "UP");
    }

    @PostMapping("/login")
    public Map<String, String> login(@RequestBody LoginRequest body) {
        String token = sessions.login(body.username(), body.pin());
        return Map.of("token", token, "fullName", store.customer(body.username()).fullName());
    }

    @GetMapping("/profile")
    public Customer profile(@RequestHeader(value = "Authorization", required = false) String auth) {
        return store.customer(sessions.requireUser(auth));
    }

    @GetMapping("/accounts")
    public List<Account> accounts(@RequestHeader(value = "Authorization", required = false) String auth) {
        return store.accountsOf(sessions.requireUser(auth));
    }

    @GetMapping("/transfers")
    public List<Transfer> history(@RequestHeader(value = "Authorization", required = false) String auth) {
        return transfers.history(sessions.requireUser(auth));
    }

    @PostMapping("/transfers")
    @ResponseStatus(HttpStatus.CREATED)
    public Transfer transfer(@RequestHeader(value = "Authorization", required = false) String auth,
                             @RequestBody TransferRequest body) {
        return transfers.transfer(sessions.requireUser(auth), body.fromAccount(), body.toAccount(), body.amount());
    }

    /** Puts balances back to the start so every test run begins from the same data. Training app only. */
    @PostMapping("/test/reset")
    public Map<String, String> reset() {
        store.reset();
        return Map.of("status", "RESET");
    }

    @ExceptionHandler(BankException.class)
    public ResponseEntity<Map<String, String>> onBankError(BankException e) {
        return ResponseEntity.status(e.getStatus()).body(Map.of("code", e.getCode(), "message", e.getMessage()));
    }

    @ExceptionHandler(HttpMessageNotReadableException.class)
    public ResponseEntity<Map<String, String>> onBadJson(HttpMessageNotReadableException e) {
        return ResponseEntity.badRequest().body(Map.of("code", "BAD_REQUEST", "message", "The request is not valid"));
    }
}
