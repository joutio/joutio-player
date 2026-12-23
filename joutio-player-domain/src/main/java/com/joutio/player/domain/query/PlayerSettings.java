package com.joutio.player.domain.query;

import com.joutio.player.domain.event.PlayerSettingsEvent;
import com.joutio.player.domain.identifier.PlayerIdentifier;
import com.joutio.player.domain.model.PlayerSettingsRules;
import com.joutio.microservice.core.domain.model.i18n.Language;
import org.jmolecules.architecture.cqrs.QueryModel;

/**
 * Les réglages privés d'un joueur ({@code GetProfileSettingsQuery}), construits par la projection depuis les faits.
 *
 * @param version séquence du dernier fait appliqué ; -1 : valeurs par défaut, rien de réglé
 */
@QueryModel
public record PlayerSettings(
        PlayerIdentifier playerId,
        Language language,
        boolean autoTrainOnTimeout,
        long version
) {

    public static PlayerSettings defaults(PlayerIdentifier playerId) {
        return new PlayerSettings(
                playerId,
                PlayerSettingsRules.DEFAULT_LANGUAGE,
                PlayerSettingsRules.DEFAULT_AUTO_TRAIN_ON_TIMEOUT,
                -1);
    }

    /** Les réglages après {@code event}, de séquence {@code sequence}. */
    public PlayerSettings apply(PlayerSettingsEvent event, long sequence) {
        return switch (event) {
            case PlayerSettingsEvent.PlayerLanguageUpdatedEvent updated -> new PlayerSettings(playerId,
                    updated.language(), autoTrainOnTimeout, sequence);
            case PlayerSettingsEvent.PlayerAutoTrainUpdatedEvent updated -> new PlayerSettings(playerId, language,
                    updated.autoTrainOnTimeout(), sequence);
        };
    }
}
