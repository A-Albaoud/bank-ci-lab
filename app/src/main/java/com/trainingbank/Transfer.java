package com.trainingbank;

import java.math.BigDecimal;

public record Transfer(String reference, String fromAccount, String toAccount, BigDecimal amount) {
}
