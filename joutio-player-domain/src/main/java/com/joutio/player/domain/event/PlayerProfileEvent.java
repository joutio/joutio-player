package com.joutio.player.domain.event;

import com.joutio.player.domain.identifier.PlayerIdentifier;
import com.joutio.player.domain.model.AvatarOptions;
import com.joutio.player.domain.model.BannerUrl;
import com.joutio.player.domain.model.CountryCode;
import com.joutio.player.domain.model.EquippedTitle;
import com.joutio.player.domain.model.PlayerBio;
import com.joutio.player.domain.model.Pseudonym;
import org.jmolecules.event.types.DomainEvent;
import org.jspecify.annotations.Nullable;

import java.time.Instant;

/** Les faits du profil public d'un joueur : chacun ne porte que ce qui change. */
public sealed interface PlayerProfileEvent extends DomainEvent {

    PlayerIdentifier playerId();

    /** Le profil d'un joueur qui vient de s'inscrire, avec son pseudonyme initial. */
    record PlayerProfileCreatedEvent(PlayerIdentifier playerId, Pseudonym pseudonym, Instant createdAt)
            implements PlayerProfileEvent {
    }

    /** {@code previousPseudonym} : celui que la réservation libère. */
    record PlayerPseudonymUpdatedEvent(PlayerIdentifier playerId, Pseudonym pseudonym, Pseudonym previousPseudonym,
                                       Instant updatedAt) implements PlayerProfileEvent {
    }

    /** {@code avatarOptions} nul : avatar par défaut. */
    record PlayerAvatarUpdatedEvent(PlayerIdentifier playerId, @Nullable AvatarOptions avatarOptions, Instant updatedAt)
            implements PlayerProfileEvent {
    }

    record PlayerBioUpdatedEvent(PlayerIdentifier playerId, @Nullable PlayerBio bio, Instant updatedAt)
            implements PlayerProfileEvent {
    }

    /** Nul : pays retiré. */
    record PlayerCountryUpdatedEvent(PlayerIdentifier playerId, @Nullable CountryCode country, Instant updatedAt)
            implements PlayerProfileEvent {
    }

    record PlayerBannerUpdatedEvent(PlayerIdentifier playerId, @Nullable BannerUrl bannerUrl, Instant updatedAt)
            implements PlayerProfileEvent {
    }

    /** Titre porté, nul : aucun. */
    record PlayerEquippedTitleUpdatedEvent(PlayerIdentifier playerId, @Nullable EquippedTitle equippedTitle,
                                           Instant updatedAt) implements PlayerProfileEvent {
    }
}
