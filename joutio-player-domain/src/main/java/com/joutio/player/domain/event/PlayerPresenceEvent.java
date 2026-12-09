package com.joutio.player.domain.event;

import com.joutio.player.domain.identifier.GameIdentifier;
import com.joutio.player.domain.identifier.PlayerIdentifier;
import com.joutio.player.domain.identifier.PlayerConnectionIdentifier;
import org.jmolecules.event.types.DomainEvent;

import java.time.Instant;

/**
 * Les faits de la présence d'un joueur ({@code PlayerPresenceAggregate}). Ses connexions viennent du BFF ; un
 * fait par passage de statut {@code ONLINE}, {@code IN_GAME} ou {@code OFFLINE}. Le passage hors ligne clôt par forfait
 * un duel en cours (game) et libère les salles du joueur (matchmaking).
 */
public sealed interface PlayerPresenceEvent extends DomainEvent {

    PlayerIdentifier playerId();

    /** Le joueur se connecte depuis un appareil ou un onglet. */
    record PlayerConnectedEvent(PlayerIdentifier playerId,
                                PlayerConnectionIdentifier connectionId,
                                Instant connectedAt) implements PlayerPresenceEvent {
    }

    /** Le joueur ferme une de ses connexions. */
    record PlayerDisconnectedEvent(PlayerIdentifier playerId,
                                   PlayerConnectionIdentifier connectionId,
                                   Instant disconnectedAt) implements PlayerPresenceEvent {
    }

    /** Le joueur passe en ligne : première connexion. */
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

    /** Le joueur passe hors ligne : sa dernière connexion est fermée. */
    record PlayerWentOfflineEvent(PlayerIdentifier playerId, Instant at) implements PlayerPresenceEvent {
    }
}
