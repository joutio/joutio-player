package com.joutio.player.infrastructure.out.persistence.mapper;

import com.joutio.player.domain.model.PresenceEntry;
import com.joutio.player.infrastructure.out.persistence.entity.PresenceEntity;

public final class PresenceEntityMapper {

    private PresenceEntityMapper() {
    }

    public static PresenceEntry toDomain(PresenceEntity entity) {
        return PresenceEntry.builder()
                .userId(entity.getUserId())
                .online(entity.isOnline())
                .gameId(entity.getGameId())
                .lastSeenAt(entity.getLastSeenAt())
                .offlineDeadlineAt(entity.getOfflineDeadlineAt())
                .version(entity.getVersion())
                .build();
    }

    public static PresenceEntity toEntity(PresenceEntry presence) {
        PresenceEntity entity = new PresenceEntity();
        entity.setUserId(presence.userId());
        entity.setOnline(presence.online());
        entity.setGameId(presence.gameId());
        entity.setLastSeenAt(presence.lastSeenAt());
        entity.setOfflineDeadlineAt(presence.offlineDeadlineAt());
        entity.setVersion(presence.version());
        return entity;
    }
}
