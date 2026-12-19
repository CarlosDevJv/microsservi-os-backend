package dev.rpgtrade.auction.repositories;

import dev.rpgtrade.auction.model.entities.OutBox;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.UUID;

public interface OutBoxRepository extends JpaRepository<OutBox, UUID> {

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("""
            SELECT outbox
            FROM OutBox outbox
            WHERE outbox.status = "PENDING" and outbox.type = "ReservarCoins"
            """)
    List<OutBox> buscarCoinsPendentes();

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("""
            SELECT outbox
            FROM OutBox outbox
            WHERE outbox.status = "PENDING" and outbox.type = "ReservarItem"
            """)
    List<OutBox> buscarItemPendentes();

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("""
            SELECT outbox
            FROM OutBox outbox
            WHERE outbox.type = "LiberarCoins" and outbox.sagaId = :sagaId
            """)
    OutBox buscarCompensarTransacao(@Param("sagaId") UUID sagaId);


}
