package com.joutio.player.domain.query;

import com.joutio.player.domain.model.FollowDirection;

/** Lectures des suivis et des blocages entre joueurs. */
public interface RelationQuery {

    /**
     * La relation ({@link com.joutio.player.domain.model.RelationResponse}) de clé {@code lecteur:cible}, puis sa valeur
     * entière à chaque changement.
     */
    record GetRelationQuery(String key) implements RelationQuery {

        public static String key(String viewerId, String targetId) {
            return viewerId + ":" + targetId;
        }

        public String viewerId() {
            int separator = key.indexOf(':');
            return separator < 0 ? key : key.substring(0, separator);
        }

        public String targetId() {
            int separator = key.indexOf(':');
            return separator < 0 ? "" : key.substring(separator + 1);
        }
    }

    /**
     * Les compteurs du joueur ({@link com.joutio.player.domain.model.FollowCountsResponse}), puis leur valeur entière
     * à chaque changement.
     */
    record GetFollowCountsQuery(String userId) implements RelationQuery {
    }

    /**
     * Une page des abonnements ou des abonnés d'un joueur ({@link com.joutio.player.domain.model.FollowPage}), les plus
     * récemment suivis d'abord.
     */
    record GetFollowsQuery(String userId, FollowDirection direction, int page, int size) implements RelationQuery {
    }

    /** Joueurs bloqués par {@code userId}, du plus récent au plus ancien ({@code List<PlayerBlock>}). */
    record GetBlockedPlayersQuery(String userId) implements RelationQuery {
    }

    /**
     * Joueurs en relation de blocage avec {@code userId}, dans un sens ou dans l'autre ({@code List<String>}) : le
     * blocage est symétrique pour les défis, les abonnements et l'appariement.
     */
    record GetBlockRelationsQuery(String userId) implements RelationQuery {
    }
}
