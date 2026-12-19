package dev.rpgtrade.inventory.state;

public enum SagaStatus {
    PENDING,
    CONFIRMING,
    COMPLETED,
    COMPENSATING,
    FAILED,
    TIMED_OUT
}
