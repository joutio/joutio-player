package com.joutio.player.infrastructure.out.persistence.repository;

import com.joutio.player.infrastructure.out.persistence.entity.PlayerProfileJpaEntity;
import org.springframework.data.domain.Limit;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface PlayerProfileJpaRepository extends JpaRepository<PlayerProfileJpaEntity, String> {

    List<PlayerProfileJpaEntity> findByPseudonymContainingIgnoreCaseOrderByPseudonymAsc(String nameQuery, Limit limit);

    long countByBannerUrl(String bannerUrl);

    List<PlayerProfileJpaEntity> findAllByPlayerIdIn(List<String> playerIds);
}
