package com.joutio.player.infrastructure.out.persistence.repository;

import com.joutio.player.infrastructure.out.persistence.entity.PresenceEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.Instant;
import java.util.List;

public interface PresenceJpaRepository
        extends JpaRepository<PresenceEntity, String> {

    @Query("""
            select p from PresenceEntity p
            where p.online = true
              and p.offlineDeadlineAt is not null
              and p.offlineDeadlineAt <= :now
              and not exists (select s from PresenceSessionEntity s where s.userId = p.userId)
            """)
    List<PresenceEntity> findDueOffline(@Param("now") Instant now);

    List<PresenceEntity> findByGameId(String gameId);

    /**
     * Transition conditionnelle : ne bascule que si l'échéance est toujours dépassée et qu'aucune
     * session n'a été rouverte entre-temps (idempotent, sûr entre instances).
     */
    @Modifying
    @Query("""
            update PresenceEntity p
            set p.online = false,
                p.offlineDeadlineAt = null
            where p.userId = :userId
              and p.online = true
              and p.offlineDeadlineAt is not null
              and p.offlineDeadlineAt <= :now
              and not exists (select s from PresenceSessionEntity s where s.userId = p.userId)
            """)
    int markOffline(@Param("userId") String userId, @Param("now") Instant now);
}
