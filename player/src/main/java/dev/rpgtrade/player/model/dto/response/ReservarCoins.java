package dev.rpgtrade.player.model.dto.response;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

import java.util.UUID;

@JsonIgnoreProperties(ignoreUnknown = true)
public record ReservarCoins(UUID sagaId, UUID sendPlayer, UUID receiverPlayer, long coins) {
}
