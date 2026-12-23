package com.joutio.player.infrastructure.out.persistence.adapter;

import com.joutio.player.application.port.out.PlayerPopularityRepositoryPort;
import com.joutio.player.domain.identifier.PlayerIdentifier;
import com.joutio.player.domain.query.PlayerPopularity;
import com.joutio.player.infrastructure.out.persistence.entity.PlayerPopularityJpaEntity;
import com.joutio.player.infrastructure.out.persistence.repository.PlayerPopularityJpaRepository;
import org.jmolecules.architecture.hexagonal.SecondaryAdapter;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.util.Optional;

@Component
@SecondaryAdapter
public class PlayerPopularityRepositoryAdapter implements PlayerPopularityRepositoryPort {

    private final PlayerPopularityJpaRepository popularities;

    public PlayerPopularityRepositoryAdapter(PlayerPopularityJpaRepository popularities) {
        this.popularities = popularities;
    }

    @Override
    @Transactional
    public PlayerPopularity save(PlayerPopularity popularity) {
        PlayerPopularityJpaEntity entity = popularities.findById(popularity.playerId().value())
                .orElseGet(() -> newEntity(popularity.playerId()));
        entity.setFollowers(popularity.followers());
        entity.setFollowing(popularity.following());
        return toPopularity(popularities.saveAndFlush(entity));
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<PlayerPopularity> find(PlayerIdentifier playerId) {
        return popularities.findById(playerId.value()).map(PlayerPopularityRepositoryAdapter::toPopularity);
    }

    @Override
    @Transactional
    public void delete(PlayerIdentifier playerId) {
        popularities.deleteById(playerId.value());
    }

    @Override
    @Transactional
    public void deleteAll() {
        popularities.deleteAllInBatch();
    }

    private static PlayerPopularityJpaEntity newEntity(PlayerIdentifier playerId) {
        PlayerPopularityJpaEntity entity = new PlayerPopularityJpaEntity();
        entity.setPlayerId(playerId.value());
        return entity;
    }

    private static PlayerPopularity toPopularity(PlayerPopularityJpaEntity entity) {
        return new PlayerPopularity(
                new PlayerIdentifier(entity.getPlayerId()),
                entity.getFollowers(),
                entity.getFollowing(),
                entity.getVersion());
    }
}
