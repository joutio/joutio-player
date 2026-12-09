package com.joutio.player.infrastructure.out.persistence.repository;

import com.joutio.player.infrastructure.out.persistence.entity.PlayerTopicFollowJpaEntity;
import com.joutio.player.infrastructure.out.persistence.entity.PlayerTopicFollowKey;
import org.springframework.data.domain.Limit;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface PlayerTopicFollowJpaRepository extends JpaRepository<PlayerTopicFollowJpaEntity, PlayerTopicFollowKey> {

    List<PlayerTopicFollowJpaEntity> findByPlayerIdAndFollowedTrueOrderByChangedAtDesc(String playerId, Limit limit);

    List<PlayerTopicFollowJpaEntity> findByPlayerId(String playerId);

    void deleteByPlayerId(String playerId);
}
