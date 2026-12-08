package com.joutio.player.domain.model;

import lombok.Builder;
import org.jspecify.annotations.Nullable;

import java.time.Instant;

/**
 * Présence d'un joueur telle que player la tient (read model éphémère, hors event store), servie en
 * {@link PlayerPresence}. La connexion suit les sessions temps réel STOMP : une
 * échéance {@code offlineDeadlineAt} est armée à la fermeture de la dernière session et confirmée par un balayeur. La
 * partie en cours suit les parties de game.
 *
 * @param online   au moins une session ouverte, ou la grâce de déconnexion pas encore échue
 * @param gameId   partie en cours, {@code null} hors partie
 * @param version  nombre de changements de statut, incrémenté à chacun
 */
@Builder(toBuilder = true)
public record PresenceEntry(
        String userId,
        boolean online,
        @Nullable String gameId,
        @Nullable Instant lastSeenAt,
        @Nullable Instant offlineDeadlineAt,
        long version
) {

    public static PresenceEntry offline(String userId) {
        return new PresenceEntry(userId, false, null, null, null, 0);
    }

    /** La présence affichée : hors ligne d'abord, puis en partie, sinon en ligne. */
    public PresenceStatus status() {
        if (!online) {
            return PresenceStatus.OFFLINE;
        }
        return gameId != null ? PresenceStatus.IN_GAME : PresenceStatus.ONLINE;
    }

    /** Ce que les autres joueurs voient de cette présence. */
    public PlayerPresence presence() {
        return new PlayerPresence(userId, status(), lastSeenAt, version);
    }
}
