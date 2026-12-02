package com.joutio.player.domain.model;

/**
 * Les compteurs d'abonnements d'un joueur en ressource
 * ({@link com.joutio.player.domain.query.RelationQuery.GetFollowCountsQuery}), émis entiers à chaque abonnement ou
 * désabonnement.
 *
 * @param version compteur de la ressource (un abonnement change les compteurs de deux joueurs)
 */
public record FollowCountsResponse(String userId, long following, long followers, long version) {
}
