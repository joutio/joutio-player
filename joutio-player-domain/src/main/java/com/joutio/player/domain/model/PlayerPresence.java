package com.joutio.player.domain.model;

import lombok.Builder;
import org.jspecify.annotations.Nullable;

import java.time.Instant;

/**
 * Présence d'un joueur (read model éphémère, hors event store). La connexion suit les sessions temps réel STOMP : une
 * échéance {@code offlineDeadlineAt} est armée à la fermeture de la dernière session et confirmée par un balayeur. La
 * partie en cours suit les parties de game.
 *
 * @param online   au moins une session ouverte, ou la grâce de déconnexion pas encore échue
 * @param gameId   partie en cours, {@code null} hors partie
 */
@Builder(toBuilder = true)
public record PlayerPresence(
        String userId,
        boolean online,
        @Nullable String gameId,
        @Nullable Instant lastSeenAt,
        @Nullable Instant offlineDeadlineAt
) {

    public static PlayerPresence offline(String userId) {
        return new PlayerPresence(userId, false, null, null, null);
    }

    /** La présence affichée : hors ligne d'abord, puis en partie, sinon en ligne. */
    public PresenceStatus status() {
        if (!online) {
            return PresenceStatus.OFFLINE;
        }
        return gameId != null ? PresenceStatus.IN_GAME : PresenceStatus.ONLINE;
    }
}
