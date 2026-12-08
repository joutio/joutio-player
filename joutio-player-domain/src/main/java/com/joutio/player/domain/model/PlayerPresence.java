package com.joutio.player.domain.model;

import org.jspecify.annotations.Nullable;
import java.time.Instant;

/**
 * La présence d'un joueur, telle que les autres la voient ({@code GetPresenceQuery}) : hors event store, servie
 * entière à chaque changement de statut.
 *
 * @param lastSeenAt dernière activité connue, {@code null} si jamais vu
 * @param version    nombre de changements de statut
 */
public record PlayerPresence(String userId, PresenceStatus status, @Nullable Instant lastSeenAt, long version) {
}
