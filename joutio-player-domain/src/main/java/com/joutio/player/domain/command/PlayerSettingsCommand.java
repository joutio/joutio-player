package com.joutio.player.domain.command;

import com.joutio.player.domain.identifier.PlayerIdentifier;
import com.joutio.player.domain.identifier.PlayerSettingsIdentifier;
import com.joutio.microservice.core.domain.model.i18n.Language;
import org.axonframework.modelling.command.TargetAggregateIdentifier;
import org.jmolecules.architecture.cqrs.Command;


/** Les réglages privés d'un joueur : une commande par réglage, envoyée par le joueur lui-même ({@code requestedBy}). */
public sealed interface PlayerSettingsCommand {

    PlayerSettingsIdentifier settingsId();

    PlayerIdentifier playerId();

    /** Langue de l'interface et des sujets. */
    @Command
    record UpdatePlayerLanguageCommand(@TargetAggregateIdentifier PlayerSettingsIdentifier settingsId,
                                       PlayerIdentifier playerId,
                                       PlayerIdentifier requestedBy,
                                       Language language) implements PlayerSettingsCommand {

        public static UpdatePlayerLanguageCommand of(PlayerIdentifier playerId,
                                                     PlayerIdentifier requestedBy,
                                                     Language language) {
            return new UpdatePlayerLanguageCommand(
                    PlayerSettingsIdentifier.of(playerId),
                    playerId,
                    requestedBy,
                    language);
        }
    }

    /** Entraînement contre le bot quand une recherche expire sans adversaire. */
    @Command
    record UpdatePlayerAutoTrainCommand(@TargetAggregateIdentifier PlayerSettingsIdentifier settingsId,
                                        PlayerIdentifier playerId,
                                        PlayerIdentifier requestedBy,
                                        boolean autoTrainOnTimeout) implements PlayerSettingsCommand {

        public static UpdatePlayerAutoTrainCommand of(PlayerIdentifier playerId,
                                                      PlayerIdentifier requestedBy,
                                                      boolean autoTrainOnTimeout) {
            return new UpdatePlayerAutoTrainCommand(
                    PlayerSettingsIdentifier.of(playerId),
                    playerId,
                    requestedBy,
                    autoTrainOnTimeout);
        }
    }
}
