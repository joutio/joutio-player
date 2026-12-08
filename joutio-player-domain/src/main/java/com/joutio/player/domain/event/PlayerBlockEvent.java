package com.joutio.player.domain.event;

import java.time.Instant;

/**
 * Un joueur en bloque un autre, ou le débloque. L'effet est symétrique (ni l'un ni l'autre ne peut défier, suivre ou
 * être apparié à l'autre) : {@code PlayerBlockedEvent} retire les abonnements entre les deux (player) et annule leurs
 * salles ouvertes (matchmaking).
 */
public sealed interface PlayerBlockEvent {

    String blockerId();

    String blockedId();

    record PlayerBlockedEvent(String blockerId, String blockedId, Instant blockedAt) implements PlayerBlockEvent {
    }

    record PlayerUnblockedEvent(String blockerId, String blockedId, Instant unblockedAt) implements PlayerBlockEvent {
    }
}
