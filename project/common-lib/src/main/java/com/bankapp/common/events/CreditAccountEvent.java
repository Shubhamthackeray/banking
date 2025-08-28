package com.bankapp.common.events;

import java.math.BigDecimal;

public class CreditAccountEvent {
    private String sagaId;
    private String accountId;
    private BigDecimal amount;
    private String description;

    public CreditAccountEvent() {}

    public CreditAccountEvent(String sagaId, String accountId, BigDecimal amount, String description) {
        this.sagaId = sagaId;
        this.accountId = accountId;
        this.amount = amount;
        this.description = description;
    }

    // Getters and Setters
    public String getSagaId() { return sagaId; }
    public void setSagaId(String sagaId) { this.sagaId = sagaId; }
    public String getAccountId() { return accountId; }
    public void setAccountId(String accountId) { this.accountId = accountId; }
    public BigDecimal getAmount() { return amount; }
    public void setAmount(BigDecimal amount) { this.amount = amount; }
    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }
}