package com.joutio.player.domain.model;

import org.jspecify.annotations.Nullable;

/**
 * Le profil public d'un joueur, tel que les autres le voient : l'état de {@code PlayerProfileAggregate}, porté entier
 * par chacun de ses événements et servi tel quel ({@code GetProfileQuery}).
 *
 * @param avatarOptions options DiceBear sérialisées, {@code null} : avatar par défaut
 * @param country       code ISO 3166-1 alpha-2
 * @param equippedTitle titre porté ({@code topicId:TIER})
 * @param version       séquence de l'événement qui porte cet état
 */
public record PlayerProfile(
        String userId,
        String pseudonym,
        @Nullable String avatarOptions,
        @Nullable String bio,
        @Nullable String country,
        @Nullable String bannerUrl,
        @Nullable String equippedTitle,
        long version
) {

    /** Le profil d'un joueur qui vient de s'inscrire : son pseudonyme seul, premier événement. */
    public static PlayerProfile of(String userId, String pseudonym) {
        return new PlayerProfile(userId, pseudonym, null, null, null, null, null, 0);
    }

    /** Le même profil, à {@code version}. */
    public PlayerProfile at(long version) {
        return new PlayerProfile(userId, pseudonym, avatarOptions, bio, country, bannerUrl, equippedTitle, version);
    }
}
