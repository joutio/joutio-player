package com.joutio.player.domain.model;

import org.jspecify.annotations.Nullable;

import java.time.Instant;

/**
 * La présence d'un joueur en ressource ({@link com.joutio.player.domain.query.PresenceQuery.GetPresenceQuery}),
 * émise entière à chaque changement de statut.
 *
 * @param lastSeenAt dernière activité connue, {@code null} si jamais vu
 * @param version    compteur de la ressource
 */
public record PresenceResponse(String userId, PresenceStatus status, @Nullable Instant lastSeenAt, long version) {

    public static PresenceResponse of(PlayerPresence presence, long version) {
        return new PresenceResponse(presence.userId(), presence.status(), presence.lastSeenAt(), version);
    }
}
