package com.joutio.player.domain.model;

import org.jspecify.annotations.Nullable;

/**
 * Le profil public d'un joueur en ressource ({@link com.joutio.player.domain.query.ProfileQuery.GetProfileQuery}) :
 * ce qu'un autre joueur voit de lui. Émis entier à chaque changement.
 *
 * @param avatarOptions options DiceBear sérialisées, {@code null} : avatar par défaut
 * @param country       code ISO 3166-1 alpha-2, {@code null} si non renseigné
 * @param version       nombre d'événements de {@code PlayerProfileAggregate} appliqués
 */
public record ProfileResponse(
        String userId,
        String pseudonym,
        @Nullable String avatarOptions,
        @Nullable String country,
        @Nullable String bio,
        @Nullable String bannerUrl,
        @Nullable String equippedTitle,
        long version
) {

    public static ProfileResponse of(String userId, PlayerProfile profile, long version) {
        return new ProfileResponse(userId, profile.pseudonym(), profile.avatarOptions(), profile.country(),
                profile.bio(), profile.bannerUrl(), profile.equippedTitle(), version);
    }
}
