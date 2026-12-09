package com.joutio.player.domain.event;

import com.joutio.player.domain.identifier.PlayerIdentifier;
import com.joutio.player.domain.model.PlayerInterests;
import com.joutio.microservice.core.domain.model.i18n.Language;
import org.jmolecules.event.types.DomainEvent;

import java.time.Instant;

/** Les faits des réglages privés d'un joueur : chacun ne porte que ce qui change. */
public sealed interface PlayerSettingsEvent extends DomainEvent {

    PlayerIdentifier playerId();

    record PlayerLanguageUpdatedEvent(PlayerIdentifier playerId, Language language, Instant updatedAt)
            implements PlayerSettingsEvent {
    }

    /** Centres d'intérêt ordonnés, le premier est l'univers principal ; vides : aucun. */
    record PlayerInterestsUpdatedEvent(PlayerIdentifier playerId, PlayerInterests interests, Instant updatedAt)
            implements PlayerSettingsEvent {
    }

    record PlayerAutoTrainUpdatedEvent(PlayerIdentifier playerId, boolean autoTrainOnTimeout, Instant updatedAt)
            implements PlayerSettingsEvent {
    }

    /** Fin (ou abandon) du parcours d'accueil, ou première partie humaine terminée. */
    record PlayerOnboardingCompletedEvent(PlayerIdentifier playerId, Instant completedAt)
            implements PlayerSettingsEvent {
    }
}
