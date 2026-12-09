package com.joutio.player.domain.query;

import com.joutio.player.domain.event.PlayerSettingsEvent;
import com.joutio.player.domain.identifier.PlayerIdentifier;
import com.joutio.player.domain.model.PlayerSettingsRules;
import com.joutio.player.domain.model.PlayerInterests;
import com.joutio.microservice.core.domain.model.i18n.Language;
import org.jmolecules.architecture.cqrs.QueryModel;
import org.jspecify.annotations.Nullable;

import java.time.Instant;

/**
 * Les réglages privés d'un joueur ({@code GetProfileSettingsQuery}), construits par la projection depuis les faits.
 *
 * @param version séquence du dernier fait appliqué ; -1 : valeurs par défaut, rien de réglé
 */
@QueryModel
public record PlayerSettings(
        PlayerIdentifier playerId,
        Language language,
        PlayerInterests interests,
        boolean autoTrainOnTimeout,
        @Nullable Instant onboardingCompletedAt,
        long version
) {

    public static PlayerSettings defaults(PlayerIdentifier playerId) {
        return new PlayerSettings(
                playerId,
                PlayerSettingsRules.DEFAULT_LANGUAGE,
                PlayerInterests.none(),
                PlayerSettingsRules.DEFAULT_AUTO_TRAIN_ON_TIMEOUT,
                null,
                -1);
    }

    /** Les réglages après {@code event}, de séquence {@code sequence}. */
    public PlayerSettings apply(PlayerSettingsEvent event, long sequence) {
        return switch (event) {
            case PlayerSettingsEvent.PlayerLanguageUpdatedEvent updated -> new PlayerSettings(playerId,
                    updated.language(), interests, autoTrainOnTimeout, onboardingCompletedAt, sequence);
            case PlayerSettingsEvent.PlayerInterestsUpdatedEvent updated -> new PlayerSettings(playerId, language,
                    updated.interests(), autoTrainOnTimeout, onboardingCompletedAt, sequence);
            case PlayerSettingsEvent.PlayerAutoTrainUpdatedEvent updated -> new PlayerSettings(playerId, language,
                    interests, updated.autoTrainOnTimeout(), onboardingCompletedAt, sequence);
            case PlayerSettingsEvent.PlayerOnboardingCompletedEvent completed -> new PlayerSettings(playerId,
                    language, interests, autoTrainOnTimeout, completed.completedAt(), sequence);
        };
    }
}
