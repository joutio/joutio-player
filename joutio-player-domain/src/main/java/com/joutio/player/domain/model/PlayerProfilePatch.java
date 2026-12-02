package com.joutio.player.domain.model;

import org.jspecify.annotations.Nullable;

/**
 * Correctif du profil public : un champ {@code null} reste inchangé ; une chaîne vide efface un champ facultatif (le
 * pseudonyme ne s'efface pas).
 */
public record PlayerProfilePatch(
        @Nullable String pseudonym,
        @Nullable String avatarOptions,
        @Nullable String bio,
        @Nullable String country,
        @Nullable String bannerUrl,
        @Nullable String equippedTitle
) {

    public static PlayerProfilePatch pseudonym(String pseudonym) {
        return new PlayerProfilePatch(pseudonym, null, null, null, null, null);
    }

    public static PlayerProfilePatch avatarOptions(String avatarOptions) {
        return new PlayerProfilePatch(null, avatarOptions, null, null, null, null);
    }

    public static PlayerProfilePatch bio(String bio) {
        return new PlayerProfilePatch(null, null, bio, null, null, null);
    }

    public static PlayerProfilePatch country(String country) {
        return new PlayerProfilePatch(null, null, null, country, null, null);
    }

    public static PlayerProfilePatch bannerUrl(String bannerUrl) {
        return new PlayerProfilePatch(null, null, null, null, bannerUrl, null);
    }

    public static PlayerProfilePatch equippedTitle(String equippedTitle) {
        return new PlayerProfilePatch(null, null, null, null, null, equippedTitle);
    }
}
