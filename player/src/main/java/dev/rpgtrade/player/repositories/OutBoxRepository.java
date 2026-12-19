package dev.rpgtrade.player.repositories;

import dev.rpgtrade.player.model.entities.OutBox;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.UUID;

public interface OutBoxRepository extends JpaRepository<OutBox, UUID> {

    @Query("""
            SELECT outbox
            FROM OutBox outbox
            WHERE outbox.status = "PENDING"
            """)
    List<OutBox> buscarPendentes();

    @Query("""
            SELECT outbox
            FROM OutBox outbox
            WHERE outbox.sagaId = :sagaId
            """)
    OutBox compensarTransacao(@Param("sagaId") UUID sagaID);
}
