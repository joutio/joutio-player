package com.joutio.player.domain.model;

/**
 * Le lien d'un joueur (lecteur) vers un autre (cible) en ressource
 * ({@link com.joutio.player.domain.query.RelationQuery.GetRelationQuery}, clé {@code lecteur:cible}, lue par le
 * lecteur seul) : il le suit, il l'a bloqué, il en est bloqué.
 *
 * @param version compteur de la ressource
 */
public record RelationResponse(
        String viewerId,
        String targetId,
        boolean following,
        boolean blocked,
        boolean blockedBy,
        long version
) {
}
