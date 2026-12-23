package com.joutio.player.domain.query;

import com.joutio.player.domain.identifier.PlayerIdentifier;

import java.util.List;

/** Lectures du profil public et des réglages. */
public interface ProfileQuery {

    /** Le profil public ({@link PlayerProfile}, {@code null} s'il n'existe pas), puis sa valeur à chaque changement. */
    record GetProfileQuery(PlayerIdentifier playerId) implements ProfileQuery {
    }

    /**
     * Les profils publics de ces joueurs ({@code List<PlayerProfile>}), dans un ordre quelconque ; un joueur sans profil
     * est absent. Lue une fois, par lot, par les écrans du BFF.
     */
    record GetProfilesByIdsQuery(List<PlayerIdentifier> playerIds) implements ProfileQuery {

        public GetProfilesByIdsQuery {
            playerIds = List.copyOf(playerIds);
        }
    }

    /**
     * Les réglages privés ({@link PlayerSettings}, valeurs par défaut à la version -1 avant tout réglage), puis sa valeur à chaque changement.
     */
    record GetProfileSettingsQuery(PlayerIdentifier playerId) implements ProfileQuery {
    }

    /** Suggestions de joueurs par pseudonyme (palette ⌘K), ordre alphabétique ({@code List<PlayerProfile>}). */
    record GetProfileSuggestionsQuery(String nameQuery, int limit) implements ProfileQuery {
    }

    /** Références des bannières de profil, par URL ({@code List<ImageReferenceCount>}, console média du BFF). */
    record CountImageReferencesQuery(List<String> imageUrls) implements ProfileQuery {

        public CountImageReferencesQuery {
            imageUrls = List.copyOf(imageUrls);
        }
    }

    /** Disponibilité d'un pseudonyme en saisie ; celui que détient déjà {@code playerId} est disponible pour lui. */
    record CheckPseudonymAvailabilityQuery(String pseudonym, PlayerIdentifier playerId) implements ProfileQuery {
    }
}
