package com.joutio.player.infrastructure.out.persistence.repository;

import com.joutio.player.infrastructure.out.persistence.entity.PlayerLockerJpaEntity;
import org.springframework.data.jpa.repository.JpaRepository;

public interface PlayerLockerJpaRepository extends JpaRepository<PlayerLockerJpaEntity, String> {
}
