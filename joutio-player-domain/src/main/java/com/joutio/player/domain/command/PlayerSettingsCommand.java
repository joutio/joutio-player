package com.joutio.player.domain.command;

import com.joutio.player.domain.identifier.PlayerIdentifier;
import com.joutio.player.domain.identifier.PlayerSettingsIdentifier;
import com.joutio.microservice.core.domain.model.i18n.Language;
import org.axonframework.modelling.command.TargetAggregateIdentifier;

import java.time.Instant;
import java.util.List;

/** Les réglages privés d'un joueur : une commande par réglage, envoyée par le joueur lui-même ({@code requestedBy}). */
public sealed interface PlayerSettingsCommand {

    PlayerSettingsIdentifier settingsId();

    PlayerIdentifier playerId();

    /** Langue de l'interface et des sujets. */
    record UpdatePlayerLanguageCommand(@TargetAggregateIdentifier PlayerSettingsIdentifier settingsId,
                                       PlayerIdentifier playerId,
                                       PlayerIdentifier requestedBy,
                                       Language language,
                                       Instant updatedAt) implements PlayerSettingsCommand {

        public static UpdatePlayerLanguageCommand of(PlayerIdentifier playerId,
                                                     PlayerIdentifier requestedBy,
                                                     Language language,
                                                     Instant updatedAt) {
            return new UpdatePlayerLanguageCommand(
                    PlayerSettingsIdentifier.of(playerId),
                    playerId,
                    requestedBy,
                    language,
                    updatedAt);
        }
    }

    /** Codes {@code TopicCategory} ordonnés, 3 au plus (le premier est l'univers principal) ; vide : aucun. */
    record UpdatePlayerInterestsCommand(@TargetAggregateIdentifier PlayerSettingsIdentifier settingsId,
                                        PlayerIdentifier playerId,
                                        PlayerIdentifier requestedBy,
                                        List<String> interests,
                                        Instant updatedAt) implements PlayerSettingsCommand {

        public UpdatePlayerInterestsCommand {
            interests = List.copyOf(interests);
        }

        public static UpdatePlayerInterestsCommand of(PlayerIdentifier playerId,
                                                      PlayerIdentifier requestedBy,
                                                      List<String> interests,
                                                      Instant updatedAt) {
            return new UpdatePlayerInterestsCommand(
                    PlayerSettingsIdentifier.of(playerId),
                    playerId,
                    requestedBy,
                    interests,
                    updatedAt);
        }
    }

    /** Entraînement contre le bot quand une recherche expire sans adversaire. */
    record UpdatePlayerAutoTrainCommand(@TargetAggregateIdentifier PlayerSettingsIdentifier settingsId,
                                        PlayerIdentifier playerId,
                                        PlayerIdentifier requestedBy,
                                        boolean autoTrainOnTimeout,
                                        Instant updatedAt) implements PlayerSettingsCommand {

        public static UpdatePlayerAutoTrainCommand of(PlayerIdentifier playerId,
                                                      PlayerIdentifier requestedBy,
                                                      boolean autoTrainOnTimeout,
                                                      Instant updatedAt) {
            return new UpdatePlayerAutoTrainCommand(
                    PlayerSettingsIdentifier.of(playerId),
                    playerId,
                    requestedBy,
                    autoTrainOnTimeout,
                    updatedAt);
        }
    }

    /** Fin du parcours d'accueil (joueur, ou première partie humaine), idempotente. */
    record CompleteOnboardingCommand(@TargetAggregateIdentifier PlayerSettingsIdentifier settingsId,
                                     PlayerIdentifier playerId,
                                     Instant completedAt) implements PlayerSettingsCommand {

        public static CompleteOnboardingCommand of(PlayerIdentifier playerId,
                                                   Instant completedAt) {
            return new CompleteOnboardingCommand(
                    PlayerSettingsIdentifier.of(playerId),
                    playerId,
                    completedAt);
        }
    }
}
