package com.joutio.player.infrastructure.out.persistence.mapper;

import com.joutio.player.domain.model.PlayerPresence;
import com.joutio.player.infrastructure.out.persistence.entity.PresenceEntity;

public final class PresenceEntityMapper {

    private PresenceEntityMapper() {
    }

    public static PlayerPresence toDomain(PresenceEntity entity) {
        return PlayerPresence.builder()
                .userId(entity.getUserId())
                .online(entity.isOnline())
                .gameId(entity.getGameId())
                .lastSeenAt(entity.getLastSeenAt())
                .offlineDeadlineAt(entity.getOfflineDeadlineAt())
                .build();
    }

    public static PresenceEntity toEntity(PlayerPresence presence) {
        PresenceEntity entity = new PresenceEntity();
        entity.setUserId(presence.userId());
        entity.setOnline(presence.online());
        entity.setGameId(presence.gameId());
        entity.setLastSeenAt(presence.lastSeenAt());
        entity.setOfflineDeadlineAt(presence.offlineDeadlineAt());
        return entity;
    }
}
