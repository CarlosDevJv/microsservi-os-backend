package dev.rpgtrade.player.model.entities;

import dev.rpgtrade.player.model.dto.request.CoinsReservados;
import dev.rpgtrade.player.model.dto.request.Rejeitado;
import dev.rpgtrade.player.model.dto.response.ReservarCoins;
import dev.rpgtrade.player.repositories.PlayerRepository;
import dev.rpgtrade.player.service.OutBoxService;
import dev.rpgtrade.player.state.OutBoxStatus;
import dev.rpgtrade.player.state.SagaStatus;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.beans.factory.annotation.Autowired;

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


    private long coins;

    public OutBox(String destino, String payload) {
        this.destino = destino;
        this.payload = payload;
    }

    public OutBox(String destino, String routingKey, String payload) {
        this.destino = destino;
        this.routingKey = routingKey;
        this.payload = payload;
    }

    public OutBox(UUID sagaId, String destino, String routingKey, String payload) {
        this.destino = destino;
        this.routingKey = routingKey;
        this.payload = payload;
        this.sagaId = sagaId;
    }

    public OutBox(String destino, String routingKey, UUID sagaId, String payload) {
        this.destino = destino;
        this.routingKey = routingKey;
        this.sagaId = sagaId;
        this.payload = payload;
    }



    public OutBox(UUID sagaId, String destino, String routingKey, String payload, long coins, String type) {
        this.sagaId = sagaId;
        this.destino = destino;
        this.routingKey = routingKey;
        this.payload = payload;
        this.coins = coins;
        this.type = type;
    }

    public OutBox(UUID sagaId, String destino, String routingKey, String payload, String type) {
        this.sagaId = sagaId;
        this.destino = destino;
        this.routingKey = routingKey;
        this.payload = payload;
        this.type = type;
    }

    public OutBox(String routingKey, String destino, String type, UUID sagaId, String payload) {
        this.routingKey = routingKey;
        this.destino = destino;
        this.type = type;
        this.sagaId = sagaId;
        this.payload = payload;
    }
}
