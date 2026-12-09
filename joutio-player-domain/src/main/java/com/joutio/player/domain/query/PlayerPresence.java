package com.joutio.player.domain.query;

import com.joutio.player.domain.event.PlayerPresenceEvent;
import com.joutio.player.domain.identifier.PlayerIdentifier;
import com.joutio.player.domain.model.PlayerPresenceStatus;
import org.jmolecules.architecture.cqrs.QueryModel;
import org.jspecify.annotations.Nullable;

import java.time.Instant;

/**
 * La présence d'un joueur, telle que les autres la voient ({@code GetPresenceQuery}), construite par la projection
 * depuis les faits de la présence.
 *
 * @param lastSeenAt dernier passage de statut, {@code null} si jamais vu
 * @param version    séquence du dernier fait appliqué ; -1 : jamais connecté
 */
@QueryModel
public record PlayerPresence(PlayerIdentifier playerId, PlayerPresenceStatus status, @Nullable Instant lastSeenAt,
                             long version) {

    public static PlayerPresence offline(PlayerIdentifier playerId) {
        return new PlayerPresence(playerId, PlayerPresenceStatus.OFFLINE, null, -1);
    }

    /** La présence après {@code event}, de séquence {@code sequence} ; une connexion sans passage de statut la garde. */
    public PlayerPresence apply(PlayerPresenceEvent event, long sequence) {
        return switch (event) {
            case PlayerPresenceEvent.PlayerWentOnlineEvent online ->
                    new PlayerPresence(playerId, PlayerPresenceStatus.ONLINE, online.at(), sequence);
            case PlayerPresenceEvent.PlayerWentInGameEvent inGame ->
                    new PlayerPresence(playerId, PlayerPresenceStatus.IN_GAME, inGame.at(), sequence);
            case PlayerPresenceEvent.PlayerWentOutOfGameEvent outOfGame ->
                    new PlayerPresence(playerId, PlayerPresenceStatus.ONLINE, outOfGame.at(), sequence);
            case PlayerPresenceEvent.PlayerWentOfflineEvent offline ->
                    new PlayerPresence(playerId, PlayerPresenceStatus.OFFLINE, offline.at(), sequence);
            case PlayerPresenceEvent.PlayerConnectedEvent ignored ->
                    new PlayerPresence(playerId, status, lastSeenAt, sequence);
            case PlayerPresenceEvent.PlayerDisconnectedEvent ignored ->
                    new PlayerPresence(playerId, status, lastSeenAt, sequence);
        };
    }
}
