package com.joutio.player.infrastructure.out.persistence.repository;

import com.joutio.player.infrastructure.out.persistence.entity.PlayerFollowEntity;
import com.joutio.player.infrastructure.out.persistence.entity.PlayerFollowKey;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

public interface PlayerFollowJpaRepository extends JpaRepository<PlayerFollowEntity, PlayerFollowKey> {

    long countByFollowerId(String followerId);

    long countByFollowedId(String followedId);

    Page<PlayerFollowEntity> findByFollowerIdOrderByFollowedAtDesc(String followerId, Pageable pageable);

    Page<PlayerFollowEntity> findByFollowedIdOrderByFollowedAtDesc(String followedId, Pageable pageable);
}
