package com.joutio.player.infrastructure.out.persistence.repository;

import com.joutio.player.infrastructure.out.persistence.entity.PlayerPresenceJpaEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface PlayerPresenceJpaRepository extends JpaRepository<PlayerPresenceJpaEntity, String> {

    List<PlayerPresenceJpaEntity> findByGameId(String gameId);
}
