package dev.rpgtrade.auction.model.entities;

import dev.rpgtrade.auction.model.enums.OutBoxStatus;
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
    private UUID Id;
    private UUID sagaId;
    private String destino;
    private String routingKey;
    @Enumerated(EnumType.STRING)
    private OutBoxStatus status = OutBoxStatus.PENDING;
    private String type;
    @Column(columnDefinition = "text")
    private String payload;
    private Instant created_at = Instant.now();
    private Instant published_at;

    public OutBox(String destino, String payload) {
        this.destino = destino;
        this.payload = payload;
    }

    public OutBox(String destino, String routingKey, String payload) {
        this.destino = destino;
        this.routingKey = routingKey;
        this.payload = payload;
    }

    public OutBox(String destino, String routingKey, UUID sagaId, String payload) {
        this.destino = destino;
        this.routingKey = routingKey;
        this.sagaId = sagaId;
        this.payload = payload;
    }

    public OutBox(String destino, String routingKey, UUID sagaId, String payload, String type) {
        this.destino = destino;
        this.routingKey = routingKey;
        this.payload = payload;
        this.sagaId = sagaId;
        this.type = type;
    }

}
