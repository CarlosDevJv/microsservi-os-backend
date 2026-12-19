package dev.rpgtrade.inventory.repositories;

import dev.rpgtrade.inventory.model.entities.Item;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface ItemRepository extends JpaRepository<Item, Long> {
    @Query("""
            SELECT item
            FROM Item item
            WHERE item.status = "STOCK" and item.id = :Id
            """)
    boolean itemEmEstoque(@Param("Id") Long Id);
}