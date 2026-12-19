package dev.rpgtrade.auction.repositories;

import dev.rpgtrade.auction.model.entities.Transacao;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.UUID;

public interface TransacaoRepository extends JpaRepository<Transacao, UUID> {

    @Query("""
            SELECT transacao
            FROM Transacao transacao
            WHERE transacao.sagaId = :sagaId
            """)
    Transacao   findTransacaoBySagaId(@Param("sagaId") UUID sagaId);

    @Query("""
            SELECT transacao
            FROM Transacao transacao
            WHERE transacao.status = "COMPENSATING" and transacao.sagaId = :sagaId
            """)
    Transacao compensarTransacao(@Param("sagaId") UUID sagaId);
}
