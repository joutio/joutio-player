package com.joutio.player.infrastructure.out.persistence.repository;

import com.joutio.player.infrastructure.out.persistence.entity.PlayerFollowJpaEntity;
import com.joutio.player.infrastructure.out.persistence.entity.PlayerFollowKey;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

import java.util.List;

public interface PlayerFollowJpaRepository extends JpaRepository<PlayerFollowJpaEntity, PlayerFollowKey>, JpaSpecificationExecutor<PlayerFollowJpaEntity> {

    List<PlayerFollowJpaEntity> findByFollowerIdOrFollowedId(String followerId, String followedId);

    void deleteByFollowerIdOrFollowedId(String followerId, String followedId);
}
