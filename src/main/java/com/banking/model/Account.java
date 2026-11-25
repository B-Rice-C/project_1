package com.banking.model;

import java.math.BigDecimal;
import java.time.OffsetDateTime;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.Setter;

@Getter
@AllArgsConstructor
public class Account {

    private final int accountId;
    private final int customerId;
    private final String accountNumber;
    private final String accountType;

    @Setter
    private BigDecimal balance;

    @Setter
    private String status;

    private final OffsetDateTime createdAt;

}