package com.joutio.player.infrastructure.out.persistence.repository;

import com.joutio.player.infrastructure.out.persistence.entity.PlayerBlockJpaEntity;
import com.joutio.player.infrastructure.out.persistence.entity.PlayerBlockKey;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

import java.util.List;

public interface PlayerBlockJpaRepository extends JpaRepository<PlayerBlockJpaEntity, PlayerBlockKey>, JpaSpecificationExecutor<PlayerBlockJpaEntity> {

    List<PlayerBlockJpaEntity> findByBlockerIdOrBlockedId(String blockerId, String blockedId);

    void deleteByBlockerIdOrBlockedId(String blockerId, String blockedId);
}
