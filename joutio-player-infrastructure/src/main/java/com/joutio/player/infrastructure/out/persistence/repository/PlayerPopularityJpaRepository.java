package com.joutio.player.infrastructure.out.persistence.repository;

import com.joutio.player.infrastructure.out.persistence.entity.PlayerPopularityJpaEntity;
import org.springframework.data.jpa.repository.JpaRepository;

public interface PlayerPopularityJpaRepository extends JpaRepository<PlayerPopularityJpaEntity, String> {
}
