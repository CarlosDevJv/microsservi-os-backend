package dev.rpgtrade.auction.model.dto;

import java.util.UUID;

public record TransacaoDto(UUID sendPlayer, UUID receiverPlayer, long coins, int ItemId) {
}
