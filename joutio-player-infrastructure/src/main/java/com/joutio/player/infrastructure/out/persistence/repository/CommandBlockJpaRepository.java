package com.joutio.player.infrastructure.out.persistence.repository;

import com.joutio.player.infrastructure.out.persistence.entity.CommandBlockJpaEntity;
import com.joutio.player.infrastructure.out.persistence.entity.CommandBlockKey;
import org.springframework.data.jpa.repository.JpaRepository;

public interface CommandBlockJpaRepository extends JpaRepository<CommandBlockJpaEntity, CommandBlockKey> {

    void deleteByIdBlockerId(String blockerId);

    void deleteByIdBlockedId(String blockedId);
}
