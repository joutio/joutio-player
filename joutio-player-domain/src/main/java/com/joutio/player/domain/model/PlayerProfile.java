package com.joutio.player.domain.model;

import org.jspecify.annotations.Nullable;

/**
 * Le profil public d'un joueur, tel que les autres le voient : l'état de {@code PlayerProfileAggregate}, porté entier
 * par chacun de ses événements.
 *
 * @param avatarOptions options DiceBear sérialisées, {@code null} : avatar par défaut
 * @param country       code ISO 3166-1 alpha-2
 * @param equippedTitle titre porté ({@code topicId:TIER})
 */
public record PlayerProfile(
        String pseudonym,
        @Nullable String avatarOptions,
        @Nullable String bio,
        @Nullable String country,
        @Nullable String bannerUrl,
        @Nullable String equippedTitle
) {

    public static PlayerProfile of(String pseudonym) {
        return new PlayerProfile(pseudonym, null, null, null, null, null);
    }
}
