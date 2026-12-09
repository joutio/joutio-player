package com.joutio.player.domain.model;

/**
 * Présence affichée d'un joueur : {@code ONLINE} tant qu'au moins une connexion est ouverte, {@code IN_GAME}
 * s'il joue en plus une partie, {@code OFFLINE} à la fermeture de sa dernière connexion.
 */
public enum PlayerPresenceStatus {
    ONLINE,
    IN_GAME,
    OFFLINE
}
