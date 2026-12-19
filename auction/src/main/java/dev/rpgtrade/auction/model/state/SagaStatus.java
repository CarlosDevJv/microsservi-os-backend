package dev.rpgtrade.auction.model.state;

public enum SagaStatus {
    PENDING,
    WAITING_ITEM,
    WAITING_COINS,
    CONFIRMED_COINS,
    CONFIRMED_ITEM,
    REJECTED,
    COMPENSATING,
    END,
}
