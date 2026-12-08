package com.joutio.player.domain.query;

import java.util.List;

/** Lectures du profil public et des réglages. */
public interface ProfileQuery {

    /**
     * Le profil public ({@link com.joutio.player.domain.model.PlayerProfile}, {@code null} s'il n'existe pas), puis
     * chaque {@code PlayerProfileEvent}.
     */
    record GetProfileQuery(String userId) implements ProfileQuery {
    }

    /**
     * Les réglages privés du joueur ({@link com.joutio.player.domain.model.PlayerSettings}, valeurs par défaut à la
     * version -1 avant tout réglage), puis chaque {@code PlayerSettingsEvent}.
     */
    record GetProfileSettingsQuery(String userId) implements ProfileQuery {
    }

    /** Suggestions de joueurs par pseudonyme (palette ⌘K), ordre alphabétique ({@code List<PlayerProfile>}). */
    record GetProfileSuggestionsQuery(String nameQuery, int limit) implements ProfileQuery {
    }

    /** Références des bannières de profil, par URL (console média du BFF). */
    record CountImageReferencesQuery(List<String> imageUrls) implements ProfileQuery {
    }

    /** Disponibilité d'un pseudonyme en saisie ; {@code userId} = joueur qui vérifie (son pseudo est « disponible »). */
    record CheckPseudonymAvailabilityQuery(String pseudonym, String userId) implements ProfileQuery {
    }
}
