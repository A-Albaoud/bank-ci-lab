package com.trainingbank;

/** A business rule was broken. Carries the HTTP status and a stable error code for tests to check. */
public class BankException extends RuntimeException {
    private final int status;
    private final String code;

    public BankException(int status, String code, String message) {
        super(message);
        this.status = status;
        this.code = code;
    }

    public int getStatus() { return status; }
    public String getCode() { return code; }
}
