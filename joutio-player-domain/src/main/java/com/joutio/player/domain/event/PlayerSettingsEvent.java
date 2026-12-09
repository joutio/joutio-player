package com.joutio.player.domain.event;

import com.joutio.player.domain.identifier.PlayerIdentifier;
import com.joutio.microservice.core.domain.model.i18n.Language;
import org.jmolecules.event.types.DomainEvent;

import java.time.Instant;
import java.util.List;

/** Les faits des réglages privés d'un joueur : chacun ne porte que ce qui change. */
public sealed interface PlayerSettingsEvent extends DomainEvent {

    PlayerIdentifier playerId();

    record PlayerLanguageUpdatedEvent(PlayerIdentifier playerId, Language language, Instant updatedAt)
            implements PlayerSettingsEvent {
    }

    /** Codes {@code TopicCategory} ordonnés, le premier est l'univers principal ; vide : aucun. */
    record PlayerInterestsUpdatedEvent(PlayerIdentifier playerId, List<String> interests, Instant updatedAt)
            implements PlayerSettingsEvent {

        public PlayerInterestsUpdatedEvent {
            interests = List.copyOf(interests);
        }
    }

    record PlayerAutoTrainUpdatedEvent(PlayerIdentifier playerId, boolean autoTrainOnTimeout, Instant updatedAt)
            implements PlayerSettingsEvent {
    }

    /** Fin (ou abandon) du parcours d'accueil, ou première partie humaine terminée. */
    record PlayerOnboardingCompletedEvent(PlayerIdentifier playerId, Instant completedAt)
            implements PlayerSettingsEvent {
    }
}
