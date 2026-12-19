package dev.rpgtrade.inventory.model.entities;

import dev.rpgtrade.inventory.state.ItemStatus;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;


@Getter @Setter @NoArgsConstructor @AllArgsConstructor
@Entity
public class Item {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long Id;
    private String name;
    @Enumerated(EnumType.STRING)
    private ItemStatus status = ItemStatus.STOCK;
}
