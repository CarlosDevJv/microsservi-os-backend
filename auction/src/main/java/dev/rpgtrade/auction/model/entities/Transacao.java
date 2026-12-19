package dev.rpgtrade.auction.model.entities;

import dev.rpgtrade.auction.model.dto.TransacaoDto;
import dev.rpgtrade.auction.model.state.SagaStatus;
import dev.rpgtrade.auction.model.enums.StepStatus;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.Instant;
import java.util.UUID;

@Getter @Setter @NoArgsConstructor @AllArgsConstructor
@Entity
public class Transacao {

    @Id @GeneratedValue(strategy = GenerationType.UUID)
    private UUID sagaId;

    // Esse serve para definir como estão os passos da transação
    @Enumerated(EnumType.STRING) private SagaStatus status;
    @Enumerated(EnumType.STRING) private StepStatus coinsStep;
    @Enumerated(EnumType.STRING) private StepStatus itemStep;

    // Informações sobre atomicidade
    private String motivoFalha;
    private Instant expiraEm; // Criar método de expiração e definar regras


    // Montagem da transação
    private UUID sendPlayer;
    private long coins;
    private long itemId;

    public Transacao(TransacaoDto transacaoDto){
        this.itemId = transacaoDto.ItemId();
        this.coins = transacaoDto.coins();
        this.sendPlayer = transacaoDto.sendPlayer();
        this.sagaId = getSagaId();
        setStatus(SagaStatus.PENDING);
        setCoinsStep(StepStatus.PENDING);
        setItemStep(StepStatus.PENDING);
    }
}
