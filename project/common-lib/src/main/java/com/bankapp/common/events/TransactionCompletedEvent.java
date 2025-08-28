package com.bankapp.common.events;

public class TransactionCompletedEvent {
    private String sagaId;
    private String accountId;
    private String transactionId;
    private boolean successful;

    public TransactionCompletedEvent() {}

    public TransactionCompletedEvent(String sagaId, String accountId, String transactionId, boolean successful) {
        this.sagaId = sagaId;
        this.accountId = accountId;
        this.transactionId = transactionId;
        this.successful = successful;
    }

    // Getters and Setters
    public String getSagaId() { return sagaId; }
    public void setSagaId(String sagaId) { this.sagaId = sagaId; }
    public String getAccountId() { return accountId; }
    public void setAccountId(String accountId) { this.accountId = accountId; }
    public String getTransactionId() { return transactionId; }
    public void setTransactionId(String transactionId) { this.transactionId = transactionId; }
    public boolean isSuccessful() { return successful; }
    public void setSuccessful(boolean successful) { this.successful = successful; }
}