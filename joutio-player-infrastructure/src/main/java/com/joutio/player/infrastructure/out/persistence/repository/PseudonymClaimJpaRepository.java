package com.joutio.player.infrastructure.out.persistence.repository;

import com.joutio.player.infrastructure.out.persistence.entity.PseudonymClaimJpaEntity;
import org.springframework.data.jpa.repository.JpaRepository;

public interface PseudonymClaimJpaRepository extends JpaRepository<PseudonymClaimJpaEntity, String> {

    void deleteByPseudonymKeyAndPlayerId(String pseudonymKey, String playerId);

    void deleteByPlayerId(String playerId);
}
