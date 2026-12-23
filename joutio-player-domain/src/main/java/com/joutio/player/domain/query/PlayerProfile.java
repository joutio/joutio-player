package com.joutio.player.domain.query;

import com.joutio.player.domain.event.PlayerLockerEvent;
import com.joutio.player.domain.event.PlayerProfileEvent;
import com.joutio.player.domain.identifier.PlayerIdentifier;
import com.joutio.player.domain.model.BannerUrl;
import com.joutio.player.domain.model.CountryCode;
import com.joutio.player.domain.model.EquippedTitle;
import com.joutio.player.domain.model.PlayerAvatar;
import com.joutio.player.domain.model.PlayerBio;
import com.joutio.player.domain.model.Pseudonym;
import lombok.Builder;
import org.jmolecules.architecture.cqrs.QueryModel;
import org.jspecify.annotations.Nullable;

/**
 * Le profil public d'un joueur, tel que les autres le voient ({@code GetProfileQuery}), construit par la projection
 * depuis les faits du profil, ce que porte son casier, et le Premium et la suspension recopiés d'identity.
 *
 * @param avatar        avatar porté (casier) ; nul : les initiales
 * @param equippedTitle titre porté (casier)
 * @param premium       Premium en cours, signe visible des autres joueurs
 * @param suspended     compte suspendu ; motif et échéance restent privés
 * @param version       version de la ligne : 0 à la création, augmentée de 1 à chaque changement
 */
@QueryModel
@Builder(toBuilder = true)
public record PlayerProfile(
        PlayerIdentifier playerId,
        Pseudonym pseudonym,
        @Nullable PlayerAvatar avatar,
        @Nullable PlayerBio bio,
        @Nullable CountryCode country,
        @Nullable BannerUrl bannerUrl,
        @Nullable EquippedTitle equippedTitle,
        boolean premium,
        boolean suspended,
        long version
) {

    public static PlayerProfile created(PlayerProfileEvent.PlayerProfileCreatedEvent event) {
        return PlayerProfile.builder()
                .playerId(event.playerId())
                .pseudonym(event.pseudonym())
                .version(0)
                .build();
    }

    /** Le profil après {@code event}. */
    public PlayerProfile apply(PlayerProfileEvent event) {
        return switch (event) {
            case PlayerProfileEvent.PlayerProfileCreatedEvent created -> created(created);
            case PlayerProfileEvent.PlayerPseudonymUpdatedEvent updated -> next().pseudonym(updated.pseudonym()).build();
            case PlayerProfileEvent.PlayerBioUpdatedEvent updated -> next().bio(updated.bio()).build();
            case PlayerProfileEvent.PlayerCountryUpdatedEvent updated -> next().country(updated.country()).build();
            case PlayerProfileEvent.PlayerBannerUpdatedEvent updated -> next().bannerUrl(updated.bannerUrl()).build();
        };
    }

    /** Le profil après ce fait du casier : seul ce qui est porté se voit, le reste ne change rien. */
    public PlayerProfile apply(PlayerLockerEvent event) {
        return switch (event) {
            case PlayerLockerEvent.PlayerAvatarWornEvent worn -> next().avatar(worn.avatar()).build();
            case PlayerLockerEvent.PlayerAvatarTakenOffEvent _ -> next().avatar(null).build();
            case PlayerLockerEvent.PlayerTitleWornEvent worn -> next().equippedTitle(worn.title()).build();
            case PlayerLockerEvent.PlayerTitleTakenOffEvent _ -> next().equippedTitle(null).build();
            case PlayerLockerEvent.PremiumCosmeticsGrantedEvent _,
                 PlayerLockerEvent.PremiumCosmeticsWithdrawnEvent _,
                 PlayerLockerEvent.RewardStyleAddedEvent _,
                 PlayerLockerEvent.ReachedTitleAddedEvent _ -> this;
        };
    }

    /** Le profil avec ce Premium ; inchangé s'il l'avait déjà. */
    public PlayerProfile withPremium(boolean value) {
        if (value == premium) {
            return this;
        }
        return next().premium(value).build();
    }

    /** Le profil avec cette suspension ; inchangé s'il l'avait déjà. */
    public PlayerProfile withSuspended(boolean value) {
        if (value == suspended) {
            return this;
        }
        return next().suspended(value).build();
    }

    private PlayerProfileBuilder next() {
        return toBuilder().version(version + 1);
    }
}
