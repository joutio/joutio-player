package com.joutio.player.domain.command;

import com.joutio.player.domain.identifier.GameIdentifier;
import com.joutio.player.domain.identifier.PlayerIdentifier;
import com.joutio.player.domain.identifier.PlayerPresenceIdentifier;
import com.joutio.player.domain.identifier.PlayerConnectionIdentifier;
import org.axonframework.modelling.command.TargetAggregateIdentifier;

import java.time.Instant;

/**
 * La présence d'un joueur : ses connexions, signalées par le BFF (seule surface temps réel), et sa partie en
 * cours, signalée par les parties de game.
 */
public sealed interface PlayerPresenceCommand {

    PlayerPresenceIdentifier presenceId();

    /** Le joueur se connecte depuis un appareil ou un onglet ; idempotente. */
    record ConnectPlayerCommand(@TargetAggregateIdentifier PlayerPresenceIdentifier presenceId,
                                PlayerIdentifier playerId,
                                PlayerConnectionIdentifier connectionId,
                                Instant connectedAt) implements PlayerPresenceCommand {

        public static ConnectPlayerCommand of(PlayerIdentifier playerId,
                                              PlayerConnectionIdentifier connectionId,
                                              Instant connectedAt) {
            return new ConnectPlayerCommand(
                    PlayerPresenceIdentifier.of(playerId),
                    playerId,
                    connectionId,
                    connectedAt);
        }
    }

    /** Le joueur ferme une connexion ; idempotente. */
    record DisconnectPlayerCommand(@TargetAggregateIdentifier PlayerPresenceIdentifier presenceId,
                                   PlayerIdentifier playerId,
                                   PlayerConnectionIdentifier connectionId,
                                   Instant disconnectedAt) implements PlayerPresenceCommand {

        public static DisconnectPlayerCommand of(PlayerIdentifier playerId,
                                                 PlayerConnectionIdentifier connectionId,
                                                 Instant disconnectedAt) {
            return new DisconnectPlayerCommand(
                    PlayerPresenceIdentifier.of(playerId),
                    playerId,
                    connectionId,
                    disconnectedAt);
        }
    }

    /** Le joueur entre dans une partie. */
    record StartPlayerGameCommand(@TargetAggregateIdentifier PlayerPresenceIdentifier presenceId,
                                  PlayerIdentifier playerId,
                                  GameIdentifier gameId,
                                  Instant startedAt) implements PlayerPresenceCommand {

        public static StartPlayerGameCommand of(PlayerIdentifier playerId,
                                                GameIdentifier gameId,
                                                Instant startedAt) {
            return new StartPlayerGameCommand(
                    PlayerPresenceIdentifier.of(playerId),
                    playerId,
                    gameId,
                    startedAt);
        }
    }

    /** La partie du joueur se termine ou est annulée. */
    record EndPlayerGameCommand(@TargetAggregateIdentifier PlayerPresenceIdentifier presenceId,
                                PlayerIdentifier playerId,
                                GameIdentifier gameId,
                                Instant endedAt) implements PlayerPresenceCommand {

        public static EndPlayerGameCommand of(PlayerIdentifier playerId,
                                              GameIdentifier gameId,
                                              Instant endedAt) {
            return new EndPlayerGameCommand(
                    PlayerPresenceIdentifier.of(playerId),
                    playerId,
                    gameId,
                    endedAt);
        }
    }
}
