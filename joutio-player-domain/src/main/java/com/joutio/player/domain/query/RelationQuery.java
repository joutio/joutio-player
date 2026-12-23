package com.joutio.player.domain.query;

import com.joutio.player.domain.identifier.PlayerIdentifier;
import com.joutio.player.domain.identifier.TopicIdentifier;
import com.joutio.microservice.core.infrastructure.in.api.request.SearchRequest;

/** Lectures des suivis de joueurs et de sujets, des blocages et de la popularité. */
public interface RelationQuery {

    /** Le suivi ({@link PlayerFollow}, {@code null} s'il n'a jamais existé), puis sa valeur à chaque changement. */
    record GetPlayerFollowQuery(PlayerIdentifier followerId, PlayerIdentifier followedId) implements RelationQuery {
    }

    /** Le blocage ({@link PlayerBlock}, {@code null} s'il n'a jamais existé), puis sa valeur à chaque changement. */
    record GetPlayerBlockQuery(PlayerIdentifier blockerId, PlayerIdentifier blockedId) implements RelationQuery {
    }

    /**
     * La popularité ({@link PlayerPopularity}, à zéro et à la version -1 tant que personne ne le suit ni n'est suivi),
     * puis la ligne entière à chaque changement.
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
     * Le suivi d'un sujet ({@link PlayerTopicFollow}, {@code null} s'il n'a jamais existé), puis sa valeur à chaque changement.
     */
    record GetPlayerTopicFollowQuery(PlayerIdentifier playerId, TopicIdentifier topicId) implements RelationQuery {
    }

    /** Les sujets suivis par le joueur ({@code List<PlayerTopicFollow>}), les plus récents d'abord, 1 000 au plus. */
    record GetFollowedTopicsQuery(PlayerIdentifier playerId) implements RelationQuery {
    }

    /**
     * Veille des sujets suivis du joueur : aucune valeur initiale ({@code null}), puis chaque suivi ou fin de suivi du
     * joueur ({@link PlayerTopicFollow}).
     */
    record WatchFollowedTopicsQuery(PlayerIdentifier playerId) implements RelationQuery {
    }

    /**
     * Veille des suivis qui touchent le joueur : aucune valeur initiale ({@code null}), puis chaque suivi ou fin de
     * suivi dont il est le suiveur ou le suivi ({@link PlayerFollow}).
     */
    record WatchFollowsQuery(PlayerIdentifier playerId) implements RelationQuery {
    }

    /**
     * Veille des blocages qui touchent le joueur : aucune valeur initiale ({@code null}), puis chaque blocage ou levée
     * dont il est le bloqueur ou le bloqué ({@link PlayerBlock}).
     */
    record WatchBlocksQuery(PlayerIdentifier playerId) implements RelationQuery {
    }

    /**
     * Les blocages en cours ({@code SearchResponse<PlayerBlock>}), par la recherche du SDK. Filtre : {@code blockerId}
     * ({@code EQUALS}), les joueurs que l'on bloque. Tri par défaut : {@code changedAt}, plus récents d'abord.
     */
    record GetBlocksQuery(SearchRequest request) implements RelationQuery {
    }
}
