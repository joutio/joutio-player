package com.joutio.player.domain.event;

import com.joutio.player.domain.identifier.PlayerIdentifier;
import org.jmolecules.event.types.DomainEvent;

import java.time.Instant;

/**
 * Un joueur en bloque un autre, ou le débloque. L'effet est symétrique (ni l'un ni l'autre ne peut défier, suivre ou
 * être apparié à l'autre) : {@code PlayerBlockedEvent} retire les abonnements entre les deux (player) et annule leurs
 * salles ouvertes (matchmaking).
 */
public sealed interface PlayerBlockEvent extends DomainEvent {

    PlayerIdentifier blockerId();

    PlayerIdentifier blockedId();

    record PlayerBlockedEvent(PlayerIdentifier blockerId, PlayerIdentifier blockedId, Instant blockedAt)
            implements PlayerBlockEvent {
    }

    record PlayerUnblockedEvent(PlayerIdentifier blockerId, PlayerIdentifier blockedId, Instant unblockedAt)
            implements PlayerBlockEvent {
    }
}
