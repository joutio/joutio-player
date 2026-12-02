package com.joutio.player.domain.model;

/**
 * Présence affichée d'un joueur : {@code ONLINE} tant qu'au moins une session temps réel est ouverte, {@code IN_GAME}
 * s'il joue en plus une partie, {@code OFFLINE} après le délai de grâce qui suit la fermeture de sa dernière session.
 */
public enum PresenceStatus {
    ONLINE,
    IN_GAME,
    OFFLINE
}
