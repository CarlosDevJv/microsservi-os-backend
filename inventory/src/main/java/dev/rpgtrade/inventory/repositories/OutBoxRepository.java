package dev.rpgtrade.inventory.repositories;

import dev.rpgtrade.inventory.model.entities.OutBox;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.UUID;

public interface OutBoxRepository extends JpaRepository<OutBox, UUID> {
}
