package com.joutio.player.domain.command;

import com.joutio.player.domain.identifier.GameIdentifier;
import com.joutio.player.domain.identifier.PlayerIdentifier;
import com.joutio.player.domain.identifier.PlayerPresenceIdentifier;
import org.axonframework.modelling.command.TargetAggregateIdentifier;
import org.jmolecules.architecture.cqrs.Command;


/**
 * La présence d'un joueur : en ligne et hors ligne, signalés par le BFF (seule surface temps réel), en partie et hors
 * partie, signalés à partir des parties de game. Chacune est idempotente.
 */
public sealed interface PlayerPresenceCommand {

    PlayerPresenceIdentifier presenceId();

    /** Le joueur arrive dans Joutio. */
    @Command
    record MarkPlayerOnlineCommand(@TargetAggregateIdentifier PlayerPresenceIdentifier presenceId,
                                   PlayerIdentifier playerId) implements PlayerPresenceCommand {

        public static MarkPlayerOnlineCommand of(PlayerIdentifier playerId) {
            return new MarkPlayerOnlineCommand(
                    PlayerPresenceIdentifier.of(playerId),
                    playerId);
        }
    }

    /** Le joueur quitte Joutio. */
    @Command
    record MarkPlayerOfflineCommand(@TargetAggregateIdentifier PlayerPresenceIdentifier presenceId,
                                    PlayerIdentifier playerId) implements PlayerPresenceCommand {

        public static MarkPlayerOfflineCommand of(PlayerIdentifier playerId) {
            return new MarkPlayerOfflineCommand(
                    PlayerPresenceIdentifier.of(playerId),
                    playerId);
        }
    }

    /** Le joueur entre dans une partie. */
    @Command
    record MarkPlayerInGameCommand(@TargetAggregateIdentifier PlayerPresenceIdentifier presenceId,
                                   PlayerIdentifier playerId,
                                   GameIdentifier gameId) implements PlayerPresenceCommand {

        public static MarkPlayerInGameCommand of(PlayerIdentifier playerId,
                                                 GameIdentifier gameId) {
            return new MarkPlayerInGameCommand(
                    PlayerPresenceIdentifier.of(playerId),
                    playerId,
                    gameId);
        }
    }

    /** La partie du joueur se termine ou est annulée. */
    @Command
    record MarkPlayerOutOfGameCommand(@TargetAggregateIdentifier PlayerPresenceIdentifier presenceId,
                                      PlayerIdentifier playerId,
                                      GameIdentifier gameId) implements PlayerPresenceCommand {

        public static MarkPlayerOutOfGameCommand of(PlayerIdentifier playerId,
                                                    GameIdentifier gameId) {
            return new MarkPlayerOutOfGameCommand(
                    PlayerPresenceIdentifier.of(playerId),
                    playerId,
                    gameId);
        }
    }
}
