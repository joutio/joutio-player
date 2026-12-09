package com.joutio.player.domain.query;

import com.joutio.player.domain.identifier.PlayerIdentifier;
import com.joutio.player.domain.identifier.TopicIdentifier;
import com.joutio.microservice.core.infrastructure.in.api.request.SearchRequest;

/** Lectures des suivis de joueurs et de sujets, des blocages et de la popularité. */
public interface RelationQuery {

    /** Le suivi ({@link PlayerFollow}, {@code null} s'il n'a jamais existé), puis chaque {@code PlayerFollowEvent}. */
    record GetPlayerFollowQuery(PlayerIdentifier followerId, PlayerIdentifier followedId) implements RelationQuery {
    }

    /** Le blocage ({@link PlayerBlock}, {@code null} s'il n'a jamais existé), puis chaque {@code PlayerBlockEvent}. */
    record GetPlayerBlockQuery(PlayerIdentifier blockerId, PlayerIdentifier blockedId) implements RelationQuery {
    }

    /**
     * La popularité ({@link PlayerPopularity}, à zéro et à la version -1 tant que personne ne le suit ni n'est suivi),
     * puis chaque {@link PlayerPopularityEvent}.
     */
    record GetPlayerPopularityQuery(PlayerIdentifier playerId) implements RelationQuery {
    }

    /**
     * Les suivis en cours ({@code SearchResponse<PlayerFollow>}), par la recherche du SDK. Filtres : {@code followerId}
     * (abonnements) ou {@code followedId} (abonnés), {@code EQUALS}. Tri par défaut : {@code changedAt}, plus récents
     * d'abord.
     */
    record GetFollowsQuery(SearchRequest request) implements RelationQuery {
    }

    /**
     * Le suivi d'un sujet ({@link PlayerTopicFollow}, {@code null} s'il n'a jamais existé), puis chaque
     * {@code PlayerTopicFollowEvent}.
     */
    record GetPlayerTopicFollowQuery(PlayerIdentifier playerId, TopicIdentifier topicId) implements RelationQuery {
    }

    /** Les sujets suivis par le joueur ({@code List<PlayerTopicFollow>}), les plus récents d'abord, 1 000 au plus. */
    record GetFollowedTopicsQuery(PlayerIdentifier playerId) implements RelationQuery {
    }

    /** Blocages en cours de {@code blockerId}, du plus récent au plus ancien ({@code List<PlayerBlock>}). */
    record GetBlockedPlayersQuery(PlayerIdentifier blockerId) implements RelationQuery {
    }

    /**
     * Joueurs en relation de blocage avec {@code playerId}, dans un sens ou dans l'autre
     * ({@code List<PlayerIdentifier>}) : le blocage est symétrique pour les défis, les abonnements et l'appariement.
     */
    record GetBlockRelationsQuery(PlayerIdentifier playerId) implements RelationQuery {
    }
}
