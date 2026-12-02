package com.joutio.player.domain.query;

import java.util.List;

/** Lectures du profil public et des réglages. */
public interface ProfileQuery {

    /**
     * Le profil public en ressource ({@link com.joutio.player.domain.model.ProfileResponse}, {@code null} s'il n'existe
     * pas), puis sa valeur entière à chaque changement.
     */
    record GetProfileQuery(String userId) implements ProfileQuery {
    }

    /**
     * Les réglages privés du joueur ({@link com.joutio.player.domain.model.ProfileSettingsResponse}), puis leur valeur
     * entière à chaque changement.
     */
    record GetProfileSettingsQuery(String userId) implements ProfileQuery {
    }

    /** Profils publics en lot ({@code List<ProfileResponse>}), les inconnus omis. */
    record GetProfilesByIdsQuery(List<String> userIds) implements ProfileQuery {
    }

    /** Suggestions de joueurs par pseudonyme (palette ⌘K), ordre alphabétique ({@code List<ProfileResponse>}). */
    record GetProfileSuggestionsQuery(String nameQuery, int limit) implements ProfileQuery {
    }

    /** Références des bannières de profil, par URL (console média du BFF). */
    record CountImageReferencesQuery(List<String> imageUrls) implements ProfileQuery {
    }

    /** Disponibilité d'un pseudonyme en saisie ; {@code userId} = joueur qui vérifie (son pseudo est « disponible »). */
    record CheckPseudonymAvailabilityQuery(String pseudonym, String userId) implements ProfileQuery {
    }
}
