package com.trainingbank;

import jakarta.annotation.PostConstruct;
import org.springframework.core.io.ClassPathResource;
import org.springframework.stereotype.Component;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.math.BigDecimal;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/** In-memory data. Customers come from the MASKED file only. */
@Component
public class BankStore {
    private final Map<String, Customer> customers = new LinkedHashMap<>();
    private final Map<String, Account> accounts = new LinkedHashMap<>();
    private final List<Transfer> transfers = new ArrayList<>();

    @PostConstruct
    public synchronized void reset() {
        customers.clear();
        accounts.clear();
        transfers.clear();
        loadCustomers();
        String iban1 = customers.get("customer1").iban();
        String iban2 = customers.get("customer2").iban();
        add(new Account("ACC-001", "customer1", iban1, new BigDecimal("5000.00")));
        add(new Account("ACC-002", "customer1", iban1, new BigDecimal("1000.00")));
        add(new Account("ACC-003", "customer2", iban2, new BigDecimal("750.00")));
    }

    private void loadCustomers() {
        try {
            String csv = new ClassPathResource("customers_masked.csv").getContentAsString(StandardCharsets.UTF_8);
            csv.lines().skip(1).filter(line -> !line.isBlank()).forEach(line -> {
                String[] c = line.split(",");
                customers.put(c[0], new Customer(c[0], c[1], c[2], c[3], c[4], c[5]));
            });
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
    }

    private void add(Account account) { accounts.put(account.getId(), account); }

    public Customer customer(String username) { return customers.get(username); }
    public Account account(String id) { return accounts.get(id); }
    public List<Account> accountsOf(String username) {
        return accounts.values().stream().filter(a -> a.getOwner().equals(username)).toList();
    }
    public List<Transfer> transfers() { return transfers; }
}
