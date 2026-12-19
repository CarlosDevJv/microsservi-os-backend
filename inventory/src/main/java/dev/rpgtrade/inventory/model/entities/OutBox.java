package dev.rpgtrade.inventory.model.entities;

import dev.rpgtrade.inventory.state.OutBoxStatus;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.Instant;
import java.util.UUID;

@Getter @Setter @NoArgsConstructor @AllArgsConstructor
@Entity
public class OutBox {

    @Id @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;
    private String destino;
    private String routingKey;
    @Enumerated(EnumType.STRING)
    private OutBoxStatus status = OutBoxStatus.PENDING;
    private String type;
    private UUID sagaId;
    @Column(columnDefinition = "text")
    private String payload;
    private Instant created_at = Instant.now();
    private Instant published_at;
    private long itemId;

    public OutBox(UUID sagaId, String destino, String routingKey) {
        this.destino = destino;
        this.routingKey = routingKey;
        this.sagaId = sagaId;
    }

    public OutBox(UUID sagaId, String destino, String routingKey, String payload, String type) {
        this.sagaId = sagaId;
        this.destino = destino;
        this.routingKey = routingKey;
        this.payload = payload;
        this.type = type;
    }

}
