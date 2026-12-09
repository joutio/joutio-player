package com.joutio.player.domain.event;

import com.joutio.player.domain.identifier.GameIdentifier;
import com.joutio.player.domain.identifier.PlayerIdentifier;
import org.jmolecules.event.types.DomainEvent;

import java.time.Instant;

/**
 * Les faits de la présence d'un joueur ({@code PlayerPresenceAggregate}) : un par passage de statut {@code ONLINE},
 * {@code IN_GAME} ou {@code OFFLINE}. Le passage hors ligne clôt par forfait un duel en cours (game) et libère les salles
 * du joueur (matchmaking).
 */
public sealed interface PlayerPresenceEvent extends DomainEvent {

    PlayerIdentifier playerId();

    /** Le joueur passe en ligne. */
    record PlayerWentOnlineEvent(PlayerIdentifier playerId, Instant at) implements PlayerPresenceEvent {
    }

    /** Le joueur, en ligne, entre dans une partie. */
    record PlayerWentInGameEvent(PlayerIdentifier playerId, GameIdentifier gameId, Instant at)
            implements PlayerPresenceEvent {
    }

    /** Le joueur, toujours en ligne, sort de sa partie (terminée ou annulée). */
    record PlayerWentOutOfGameEvent(PlayerIdentifier playerId, GameIdentifier gameId, Instant at)
            implements PlayerPresenceEvent {
    }

    /** Le joueur passe hors ligne, en partie ou non. */
    record PlayerWentOfflineEvent(PlayerIdentifier playerId, Instant at) implements PlayerPresenceEvent {
    }
}
