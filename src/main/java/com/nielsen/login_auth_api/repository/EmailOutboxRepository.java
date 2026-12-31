package com.nielsen.login_auth_api.repository;

import com.nielsen.login_auth_api.model.entities.EmailOutbox;
import com.nielsen.login_auth_api.model.enums.EmailStatus;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

public interface EmailOutboxRepository extends JpaRepository<EmailOutbox, UUID> {

    @Query("""
        SELECT e FROM EmailOutbox e
        WHERE e.status = :status
          AND e.proximaTentativa <= :agora
        ORDER BY e.proximaTentativa ASC
    """)
    List<EmailOutbox> buscarPendentesParaEnvio(
            @Param("status") EmailStatus status,
            @Param("agora") Instant agora,
            Pageable pageable
    );

//    @Modifying(clearAutomatically = true)
//    @Query("""
//        UPDATE EmailOutbox e
//        SET e.status = :novoStatus,
//            e.bloqueadoEm = NULL,
//            e.proximaTentativa = :agora,
//            e.ultimoErro = 'Recuperado automaticamente após timeout em PROCESSING'
//        WHERE e.status = :statusAtual
//          AND e.bloqueadoEm < :limiteTempo
//    """)
//    int recuperarEmailsPresos(
//            @Param("statusAtual") EmailStatus statusAtual,
//            @Param("novoStatus") EmailStatus novoStatus,
//            @Param("limiteTempo") Instant limiteTempo,
//            @Param("agora") Instant agora
//    );

    @Modifying(clearAutomatically = true)
    @Query("""
        UPDATE EmailOutbox e
        SET e.tentativas = e.tentativas + 1,
            e.status = CASE
                WHEN (e.tentativas + 1) >= e.maxTentativas THEN :statusFailed
                ELSE :statusPending
            END,
            e.bloqueadoEm = NULL,
            e.proximaTentativa = :agora,
            e.ultimoErro = 'Recuperado após timeout em PROCESSING (possível poison pill)'
        WHERE e.status = :statusProcessing
          AND e.bloqueadoEm < :limiteTempo
    """)
    int recuperarEmailsPresos(
            @Param("statusProcessing") EmailStatus statusProcessing,
            @Param("statusPending") EmailStatus statusPending,
            @Param("statusFailed") EmailStatus statusFailed,
            @Param("limiteTempo") Instant limiteTempo,
            @Param("agora") Instant agora
    );
}