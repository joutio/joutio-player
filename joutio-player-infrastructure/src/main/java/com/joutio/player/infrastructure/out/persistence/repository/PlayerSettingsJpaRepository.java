package com.joutio.player.infrastructure.out.persistence.repository;

import com.joutio.player.infrastructure.out.persistence.entity.PlayerSettingsEntity;
import org.springframework.data.jpa.repository.JpaRepository;

public interface PlayerSettingsJpaRepository extends JpaRepository<PlayerSettingsEntity, String> {
}
