package com.banking.model;

import java.math.BigDecimal;
import java.time.OffsetDateTime;

import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public class Transaction {
    private final int transactionId;
    private final int accountId;
    private final Integer otherAccountId;
    private final Integer initiatedEmployeeId;
    private final String transactionType;
    private final BigDecimal amount;
    private final BigDecimal resultBalance;
    private final Integer transferId;
    private final OffsetDateTime createdAt;
}