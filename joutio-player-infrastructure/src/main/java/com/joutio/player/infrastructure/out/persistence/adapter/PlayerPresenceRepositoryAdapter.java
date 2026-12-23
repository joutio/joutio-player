package com.joutio.player.infrastructure.out.persistence.adapter;

import com.joutio.player.application.port.out.PlayerPresenceRepositoryPort;
import com.joutio.player.domain.identifier.GameIdentifier;
import com.joutio.player.domain.identifier.PlayerIdentifier;
import com.joutio.player.domain.model.PlayerPresenceStatus;
import com.joutio.player.domain.query.PlayerPresence;
import com.joutio.player.infrastructure.out.persistence.entity.PlayerPresenceJpaEntity;
import com.joutio.player.infrastructure.out.persistence.repository.PlayerPresenceJpaRepository;
import org.jmolecules.architecture.hexagonal.SecondaryAdapter;
import org.jspecify.annotations.Nullable;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

@Component
@SecondaryAdapter
public class PlayerPresenceRepositoryAdapter implements PlayerPresenceRepositoryPort {

    private final PlayerPresenceJpaRepository presences;

    public PlayerPresenceRepositoryAdapter(PlayerPresenceJpaRepository presences) {
        this.presences = presences;
    }

    @Override
    @Transactional
    public void save(PlayerPresence presence, @Nullable GameIdentifier gameId) {
        PlayerPresenceJpaEntity entity = new PlayerPresenceJpaEntity();
        entity.setPlayerId(presence.playerId().value());
        entity.setStatus(presence.status().name());
        entity.setLastSeenAt(presence.lastSeenAt());
        if (gameId != null) {
            entity.setGameId(gameId.value());
        }
        entity.setVersion(presence.version());
        presences.save(entity);
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<PlayerPresence> find(PlayerIdentifier playerId) {
        return presences.findById(playerId.value()).map(PlayerPresenceRepositoryAdapter::toPresence);
    }

    @Override
    @Transactional(readOnly = true)
    public List<PlayerPresence> findAll(List<PlayerIdentifier> playerIds) {
        List<String> ids = playerIds.stream().map(PlayerIdentifier::value).toList();
        return presences.findAllById(ids).stream()
                .map(PlayerPresenceRepositoryAdapter::toPresence)
                .toList();
    }

    private static PlayerPresence toPresence(PlayerPresenceJpaEntity entity) {
        return new PlayerPresence(
                new PlayerIdentifier(entity.getPlayerId()),
                PlayerPresenceStatus.valueOf(entity.getStatus()),
                entity.getLastSeenAt(),
                entity.getVersion());
    }

    @Override
    @Transactional(readOnly = true)
    public List<PlayerIdentifier> findPlayersInGame(GameIdentifier gameId) {
        return presences.findByGameId(gameId.value()).stream()
                .map(entity -> new PlayerIdentifier(entity.getPlayerId()))
                .toList();
    }

    @Override
    @Transactional
    public void delete(PlayerIdentifier playerId) {
        presences.deleteById(playerId.value());
    }
}
