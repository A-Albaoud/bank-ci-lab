package com.trainingbank;

/** A customer row from customers_masked.csv. */
public record Customer(String username, String fullName, String nationalId, String mobile, String email, String iban) {
}
