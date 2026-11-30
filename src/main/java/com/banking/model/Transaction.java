package com.banking.model;

import java.math.BigDecimal;
import java.time.OffsetDateTime;

import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public class Transaction {

    private int transactionId;
    private int accountId;
    private Integer otherAccountId;
    private Integer initiatedEmployeeId;
    private String transactionType;
    private BigDecimal amount;
    private BigDecimal resultBalance;
    private String transferId;
    private OffsetDateTime createdAt;

    // Constructor for deposits and withdrawals
    public Transaction(int accountId, String transactionType,
            BigDecimal amount, BigDecimal resultBalance) {

        this(0, accountId, null, null, transactionType,
                amount, resultBalance, null, null);
    }

    // Constructor for transfers and wires
    public Transaction(int accountId, int otherAccountId,
            Integer initiatedEmployeeId, String transactionType,
            BigDecimal amount, BigDecimal resultBalance, String transferId) {

        this(0, accountId, otherAccountId, initiatedEmployeeId,
                transactionType, amount, resultBalance, transferId, null);
    }
}