package com.joutio.player.application.service;

import com.joutio.player.domain.event.PresenceEvent;
import com.joutio.player.domain.model.PlayerPresence;
import com.joutio.player.domain.model.PresenceResponse;
import com.joutio.player.domain.model.PresenceRules;
import com.joutio.player.domain.port.in.PresenceUseCase;
import com.joutio.player.domain.port.out.LiveVersionPort;
import com.joutio.player.domain.port.out.PresenceRepositoryPort;
import com.joutio.player.domain.query.PresenceQuery;
import org.axonframework.eventhandling.gateway.EventGateway;
import org.axonframework.queryhandling.QueryUpdateEmitter;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.util.List;
import java.util.Objects;
import java.util.function.UnaryOperator;

/**
 * Présence joueur : connexion pilotée par les sessions temps réel STOMP **du BFF**, partie en cours par les parties de
 * game. Read model éphémère, hors event store.
 *
 * <p>Le BFF (seule surface STOMP) signale les connexions et déconnexions par {@code PresenceCommand}. Une session
 * ouverte met le joueur en ligne ; la fermeture de la dernière session arme une échéance de grâce en base
 * ({@code offline_deadline_at}), confirmée par le balayeur périodique. Chaque changement de statut émet la ressource
 * {@code presence} entière ; seul le passage hors ligne confirmé publie un événement ({@code PlayerWentOfflineEvent}),
 * pour le forfait chez game et les salles chez matchmaking.</p>
 */
@Service
public class PresenceService implements PresenceUseCase {

    static final String PRESENCE = "presence";

    private final PresenceRepositoryPort presenceRepositoryPort;
    private final EventGateway eventGateway;
    private final LiveVersionPort versions;
    private final QueryUpdateEmitter emitter;

    public PresenceService(PresenceRepositoryPort presenceRepositoryPort,
                           EventGateway eventGateway,
                           LiveVersionPort versions,
                           QueryUpdateEmitter emitter) {
        this.presenceRepositoryPort = presenceRepositoryPort;
        this.eventGateway = eventGateway;
        this.versions = versions;
        this.emitter = emitter;
    }

    /** La présence en ressource, à sa version courante. */
    public PresenceResponse resource(String userId) {
        return PresenceResponse.of(get(userId), versions.current(PRESENCE, userId));
    }

    @Override
    public PlayerPresence sessionConnected(String sessionId, String userId, String instanceId) {
        presenceRepositoryPort.addSession(sessionId, userId, instanceId);
        Instant now = Instant.now();
        return change(userId, current -> current.toBuilder().online(true).lastSeenAt(now).offlineDeadlineAt(null)
                .build());
    }

    @Override
    public PlayerPresence sessionDisconnected(String sessionId, String userId) {
        presenceRepositoryPort.removeSession(sessionId);
        if (presenceRepositoryPort.countSessions(userId) == 0) {
            // Dernière session fermée : « last seen » figé et échéance de grâce armée ; le balayeur confirmera le passage
            // hors ligne si aucune reconnexion n'intervient.
            armOfflineDeadline(userId, Instant.now());
        }
        return get(userId);
    }

    @Override
    public void gameStarted(String userId, String gameId) {
        change(userId, current -> current.toBuilder().gameId(gameId).build());
    }

    @Override
    public void gameEnded(String gameId) {
        presenceRepositoryPort.findByGameId(gameId)
                .forEach(presence -> change(presence.userId(), current -> current.toBuilder().gameId(null).build()));
    }

    @Override
    public PlayerPresence get(String userId) {
        return presenceRepositoryPort.findById(userId).orElseGet(() -> PlayerPresence.offline(userId));
    }

    @Override
    public void resetInstanceSessions(String instanceId, Instant startedAt) {
        List<String> affectedUsers = presenceRepositoryPort.userIdsByInstanceBefore(instanceId, startedAt);
        presenceRepositoryPort.deleteSessionsByInstanceBefore(instanceId, startedAt);
        Instant now = Instant.now();
        affectedUsers.stream()
                .filter(userId -> presenceRepositoryPort.countSessions(userId) == 0)
                .forEach(userId -> armOfflineDeadline(userId, now));
    }

    @Override
    public void renewSessions(List<String> sessionIds) {
        if (sessionIds == null || sessionIds.isEmpty()) {
            return;
        }
        presenceRepositoryPort.touchSessions(sessionIds, Instant.now());
    }

    @Override
    public void expireStaleSessions() {
        Instant now = Instant.now();
        Instant cutoff = now.minus(PresenceRules.SESSION_LEASE_TTL);
        List<String> affectedUsers = presenceRepositoryPort.findStaleSessionUserIds(cutoff);
        if (affectedUsers.isEmpty()) {
            return;
        }
        presenceRepositoryPort.deleteStaleSessions(cutoff);
        Instant deadline = now.plus(PresenceRules.DISCONNECT_GRACE);
        affectedUsers.stream()
                .filter(userId -> presenceRepositoryPort.countSessions(userId) == 0)
                .forEach(userId -> presenceRepositoryPort.findById(userId)
                        .filter(PlayerPresence::online)
                        .ifPresent(current -> presenceRepositoryPort.save(current.toBuilder()
                                .offlineDeadlineAt(deadline)
                                .build())));
    }

    @Override
    public void expireOfflineDeadlines() {
        Instant now = Instant.now();
        presenceRepositoryPort.findDueOffline(now).forEach(presence -> {
            if (presenceRepositoryPort.markOffline(presence.userId(), now)) {
                eventGateway.publish(new PresenceEvent.PlayerWentOfflineEvent(presence.userId(), presence.lastSeenAt()));
                emit(presence.toBuilder().online(false).offlineDeadlineAt(null).build());
            }
        });
    }

    private void armOfflineDeadline(String userId, Instant now) {
        presenceRepositoryPort.findById(userId).ifPresent(current -> presenceRepositoryPort.save(current.toBuilder()
                .lastSeenAt(now)
                .offlineDeadlineAt(now.plus(PresenceRules.DISCONNECT_GRACE))
                .build()));
    }

    /** Applique le changement ; un nouveau statut est émis entier à ses abonnés, avec la version suivante. */
    private PlayerPresence change(String userId, UnaryOperator<PlayerPresence> change) {
        PlayerPresence before = get(userId);
        PlayerPresence after = presenceRepositoryPort.save(change.apply(before));
        if (!Objects.equals(before.status(), after.status())) {
            emit(after);
        }
        return after;
    }

    private void emit(PlayerPresence presence) {
        long version = versions.increment(PRESENCE, presence.userId());
        emitter.emit(PresenceQuery.GetPresenceQuery.class, query -> query.userId().equals(presence.userId()),
                PresenceResponse.of(presence, version));
    }
}
