package com.joutio.player.domain.event;

import com.joutio.player.domain.identifier.PlayerIdentifier;
import com.joutio.player.domain.model.EquippedTitle;
import org.jmolecules.event.types.DomainEvent;
import org.jspecify.annotations.Nullable;

import java.time.Instant;

/** Les faits du profil public d'un joueur : chacun ne porte que ce qui change. */
public sealed interface PlayerProfileEvent extends DomainEvent {

    PlayerIdentifier playerId();

    /** Le profil d'un joueur qui vient de s'inscrire, avec son pseudonyme initial. */
    record PlayerProfileCreatedEvent(PlayerIdentifier playerId, String pseudonym, Instant createdAt)
            implements PlayerProfileEvent {
    }

    /** {@code previousPseudonym} : celui que la réservation libère. */
    record PlayerPseudonymUpdatedEvent(PlayerIdentifier playerId, String pseudonym, String previousPseudonym,
                                       Instant updatedAt) implements PlayerProfileEvent {
    }

    /** {@code avatarOptions} nul : avatar par défaut. */
    record PlayerAvatarUpdatedEvent(PlayerIdentifier playerId, @Nullable String avatarOptions, Instant updatedAt)
            implements PlayerProfileEvent {
    }

    record PlayerBioUpdatedEvent(PlayerIdentifier playerId, @Nullable String bio, Instant updatedAt)
            implements PlayerProfileEvent {
    }

    /** Code ISO 3166-1 alpha-2, nul : pays retiré. */
    record PlayerCountryUpdatedEvent(PlayerIdentifier playerId, @Nullable String country, Instant updatedAt)
            implements PlayerProfileEvent {
    }

    record PlayerBannerUpdatedEvent(PlayerIdentifier playerId, @Nullable String bannerUrl, Instant updatedAt)
            implements PlayerProfileEvent {
    }

    /** Titre porté, nul : aucun. */
    record PlayerEquippedTitleUpdatedEvent(PlayerIdentifier playerId, @Nullable EquippedTitle equippedTitle,
                                           Instant updatedAt) implements PlayerProfileEvent {
    }
}
