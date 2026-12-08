package com.joutio.player.infrastructure.out.persistence.adapter;

import com.joutio.player.domain.model.PlayerPopularity;
import com.joutio.player.domain.port.out.PlayerPopularityRepositoryPort;
import com.joutio.player.infrastructure.out.persistence.entity.PlayerPopularityEntity;
import com.joutio.player.infrastructure.out.persistence.repository.PlayerPopularityJpaRepository;
import org.springframework.stereotype.Component;

import java.util.Optional;

@Component
public class PlayerPopularityRepositoryAdapter implements PlayerPopularityRepositoryPort {

    private final PlayerPopularityJpaRepository popularities;

    public PlayerPopularityRepositoryAdapter(PlayerPopularityJpaRepository popularities) {
        this.popularities = popularities;
    }

    @Override
    public void save(PlayerPopularity popularity) {
        PlayerPopularityEntity entity = new PlayerPopularityEntity();
        entity.setUserId(popularity.userId());
        entity.setFollowers(popularity.followers());
        entity.setFollowing(popularity.following());
        entity.setVersion(popularity.version());
        popularities.save(entity);
    }

    @Override
    public Optional<PlayerPopularity> find(String userId) {
        return popularities.findById(userId).map(entity -> new PlayerPopularity(entity.getUserId(),
                entity.getFollowers(), entity.getFollowing(), entity.getVersion()));
    }
}
