package com.icici.imobile.testdata;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

/**
 * Bank account associated with a test user.
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@JsonIgnoreProperties(ignoreUnknown = true)
public class Account {
    private String accountNumber;
    private String accountType;        // SAVINGS, CURRENT, SALARY
    private String ifsc;
    private String branch;
    private BigDecimal balance;
    private String currency;
    private String status;             // ACTIVE, DORMANT, BLOCKED
}
