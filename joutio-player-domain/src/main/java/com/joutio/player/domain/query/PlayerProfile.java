package com.joutio.player.domain.query;

import com.joutio.player.domain.event.PlayerProfileEvent;
import com.joutio.player.domain.identifier.PlayerIdentifier;
import com.joutio.player.domain.model.AvatarOptions;
import com.joutio.player.domain.model.BannerUrl;
import com.joutio.player.domain.model.CountryCode;
import com.joutio.player.domain.model.EquippedTitle;
import com.joutio.player.domain.model.PlayerBio;
import com.joutio.player.domain.model.Pseudonym;
import org.jmolecules.architecture.cqrs.QueryModel;
import org.jspecify.annotations.Nullable;

/**
 * Le profil public d'un joueur, tel que les autres le voient ({@code GetProfileQuery}), construit par la projection
 * depuis les faits du profil.
 *
 * @param version séquence du dernier fait appliqué
 */
@QueryModel
public record PlayerProfile(
        PlayerIdentifier playerId,
        Pseudonym pseudonym,
        @Nullable AvatarOptions avatarOptions,
        @Nullable PlayerBio bio,
        @Nullable CountryCode country,
        @Nullable BannerUrl bannerUrl,
        @Nullable EquippedTitle equippedTitle,
        long version
) {

    public static PlayerProfile created(PlayerProfileEvent.PlayerProfileCreatedEvent event, long sequence) {
        return new PlayerProfile(event.playerId(), event.pseudonym(), null, null, null, null, null, sequence);
    }

    /** Le profil après {@code event}, de séquence {@code sequence}. */
    public PlayerProfile apply(PlayerProfileEvent event, long sequence) {
        return switch (event) {
            case PlayerProfileEvent.PlayerProfileCreatedEvent created -> created(created, sequence);
            case PlayerProfileEvent.PlayerPseudonymUpdatedEvent updated -> new PlayerProfile(playerId,
                    updated.pseudonym(), avatarOptions, bio, country, bannerUrl, equippedTitle, sequence);
            case PlayerProfileEvent.PlayerAvatarUpdatedEvent updated -> new PlayerProfile(playerId, pseudonym,
                    updated.avatarOptions(), bio, country, bannerUrl, equippedTitle, sequence);
            case PlayerProfileEvent.PlayerBioUpdatedEvent updated -> new PlayerProfile(playerId, pseudonym,
                    avatarOptions, updated.bio(), country, bannerUrl, equippedTitle, sequence);
            case PlayerProfileEvent.PlayerCountryUpdatedEvent updated -> new PlayerProfile(playerId, pseudonym,
                    avatarOptions, bio, updated.country(), bannerUrl, equippedTitle, sequence);
            case PlayerProfileEvent.PlayerBannerUpdatedEvent updated -> new PlayerProfile(playerId, pseudonym,
                    avatarOptions, bio, country, updated.bannerUrl(), equippedTitle, sequence);
            case PlayerProfileEvent.PlayerEquippedTitleUpdatedEvent updated -> new PlayerProfile(playerId, pseudonym,
                    avatarOptions, bio, country, bannerUrl, updated.equippedTitle(), sequence);
        };
    }
}
