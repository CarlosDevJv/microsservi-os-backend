package dev.rpgtrade.player.repositories;

import dev.rpgtrade.player.model.entities.Player;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.UUID;

public interface PlayerRepository extends JpaRepository<Player, UUID> {
}
