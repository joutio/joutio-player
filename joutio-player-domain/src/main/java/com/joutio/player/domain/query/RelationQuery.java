package com.joutio.player.domain.query;

import com.joutio.player.domain.model.FollowDirection;

/** Lectures des suivis et des blocages entre joueurs. */
public interface RelationQuery {

    /**
     * Le suivi ({@link com.joutio.player.domain.model.PlayerFollow}, {@code null} s'il n'a jamais existé) de clé
     * {@code suiveur:suivi}, puis chaque {@code PlayerFollowEvent}.
     */
    record GetPlayerFollowQuery(String key) implements RelationQuery {

        public String followerId() {
            int separator = key.indexOf(':');
            return separator < 0 ? key : key.substring(0, separator);
        }

        public String followedId() {
            int separator = key.indexOf(':');
            return separator < 0 ? "" : key.substring(separator + 1);
        }
    }

    /**
     * Le blocage ({@link com.joutio.player.domain.model.PlayerBlock}, {@code null} s'il n'a jamais existé) de clé
     * {@code bloqueur:bloqué}, puis chaque {@code PlayerBlockEvent}.
     */
    record GetPlayerBlockQuery(String key) implements RelationQuery {

        public String blockerId() {
            int separator = key.indexOf(':');
            return separator < 0 ? key : key.substring(0, separator);
        }

        public String blockedId() {
            int separator = key.indexOf(':');
            return separator < 0 ? "" : key.substring(separator + 1);
        }
    }

    /**
     * La popularité du joueur ({@link com.joutio.player.domain.model.PlayerPopularity}, {@code null} tant que personne
     * ne le suit ni n'est suivi), puis chaque {@code PlayerPopularityEvent}.
     */
    record GetPlayerPopularityQuery(String userId) implements RelationQuery {
    }

    /**
     * Une page des abonnements ou des abonnés d'un joueur ({@link com.joutio.player.domain.model.FollowPage}), les plus
     * récemment suivis d'abord.
     */
    record GetFollowsQuery(String userId, FollowDirection direction, int page, int size) implements RelationQuery {
    }

    /** Blocages en cours de {@code userId}, du plus récent au plus ancien ({@code List<PlayerBlock>}). */
    record GetBlockedPlayersQuery(String userId) implements RelationQuery {
    }

    /**
     * Joueurs en relation de blocage avec {@code userId}, dans un sens ou dans l'autre ({@code List<String>}) : le
     * blocage est symétrique pour les défis, les abonnements et l'appariement.
     */
    record GetBlockRelationsQuery(String userId) implements RelationQuery {
    }
}
