package dev.rpgtrade.auction.model.dto.request;

import java.util.UUID;

public record ReservarCoins(UUID sagaId, UUID sendPlayer, UUID receiverPlayer, long coins) {
}
