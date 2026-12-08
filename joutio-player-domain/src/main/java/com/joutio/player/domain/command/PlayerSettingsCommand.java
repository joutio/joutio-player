package com.joutio.player.domain.command;

import com.joutio.player.domain.model.PlayerSettingsPatch;
import org.axonframework.modelling.command.TargetAggregateIdentifier;

import java.time.Instant;

/** Les réglages privés d'un joueur, identifiés par {@code settings:<userId>} ({@link #settingsId}). */
public interface PlayerSettingsCommand {

    static String settingsId(String userId) {
        return "settings:" + userId;
    }

    /** Édition par le joueur lui-même ({@code requestedBy}), par correctif. */
    record EditPlayerSettingsCommand(@TargetAggregateIdentifier String settingsId,
                                     String userId,
                                     String requestedBy,
                                     PlayerSettingsPatch patch
    ) implements PlayerSettingsCommand {

        public static EditPlayerSettingsCommand of(String userId, String requestedBy, PlayerSettingsPatch patch) {
            return new EditPlayerSettingsCommand(PlayerSettingsCommand.settingsId(userId), userId, requestedBy, patch);
        }
    }

    /** Fin du parcours d'accueil (joueur, ou première partie humaine), idempotente. */
    record CompleteOnboardingCommand(@TargetAggregateIdentifier String settingsId, String userId, Instant completedAt)
            implements PlayerSettingsCommand {

        public static CompleteOnboardingCommand of(String userId, Instant completedAt) {
            return new CompleteOnboardingCommand(PlayerSettingsCommand.settingsId(userId), userId, completedAt);
        }
    }
}
