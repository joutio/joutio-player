package com.joutio.player.application.service;

import com.joutio.player.domain.model.PlayerPresence;
import com.joutio.player.domain.query.PresenceQuery;
import org.axonframework.queryhandling.QueryUpdateEmitter;
import com.joutio.player.domain.event.PresenceEvent;
import com.joutio.player.domain.model.PresenceEntry;
import com.joutio.player.domain.model.PresenceRules;
import com.joutio.player.domain.model.PresenceStatus;
import com.joutio.player.domain.port.out.PresenceRepositoryPort;
import org.axonframework.eventhandling.gateway.EventGateway;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.time.Instant;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;

class PresenceServiceTest {

    private InMemoryPresenceRepository repository;
    private EventGateway eventGateway;
    private PresenceService service;

    private final QueryUpdateEmitter emitter = mock(QueryUpdateEmitter.class);

    @BeforeEach
    void setUp() {
        repository = new InMemoryPresenceRepository();
        eventGateway = mock(EventGateway.class);
        service = new PresenceService(repository, eventGateway, emitter);
    }

    @Test
    void firstSessionMarksPlayerOnlineWithoutDomainEvent() {
        PresenceEntry presence = service.sessionConnected("s1", "u1", "bff:1");

        assertThat(presence.status()).isEqualTo(PresenceStatus.ONLINE);
        assertThat(presence.lastSeenAt()).isNotNull();
        assertThat(presence.offlineDeadlineAt()).isNull();
        verify(eventGateway, never()).publish(any(Object.class));
    }

    @Test
    void goingOnlineEmitsThePresenceToItsSubscribersWithTheNextVersion() {
        service.sessionConnected("s1", "u1", "bff:1");
        service.sessionConnected("s2", "u1", "bff:1");

        org.mockito.ArgumentCaptor<Object> update = org.mockito.ArgumentCaptor.forClass(Object.class);
        verify(emitter, times(1)).emit(org.mockito.ArgumentMatchers.eq(PresenceQuery.GetPresenceQuery.class), any(),
                update.capture());
        assertThat(update.getValue()).isEqualTo(new PlayerPresence("u1", PresenceStatus.ONLINE,
                ((PlayerPresence) update.getValue()).lastSeenAt(), 1));
    }

    @Test
    void aGameOfAnOnlinePlayerShowsHimInGameUntilItEnds() {
        service.sessionConnected("s1", "u1", "bff:1");

        service.gameStarted("u1", "g1");
        assertThat(service.get("u1").status()).isEqualTo(PresenceStatus.IN_GAME);

        service.gameEnded("g2");
        assertThat(service.get("u1").status()).isEqualTo(PresenceStatus.IN_GAME);
        service.gameEnded("g1");
        assertThat(service.get("u1").status()).isEqualTo(PresenceStatus.ONLINE);
        verify(emitter, times(3)).emit(org.mockito.ArgumentMatchers.eq(PresenceQuery.GetPresenceQuery.class), any(),
                any(Object.class));
    }

    @Test
    void anOfflinePlayerStaysOfflineDuringHisGame() {
        service.gameStarted("u1", "g1");

        assertThat(service.get("u1").status()).isEqualTo(PresenceStatus.OFFLINE);
        verify(emitter, never()).emit(org.mockito.ArgumentMatchers.eq(PresenceQuery.GetPresenceQuery.class), any(),
                any(Object.class));
    }

    @Test
    void closingLastSessionArmsOfflineDeadlineAndStaysOnline() {
        service.sessionConnected("s1", "u1", "bff:1");

        PresenceEntry presence = service.sessionDisconnected("s1", "u1");

        assertThat(presence.status()).isEqualTo(PresenceStatus.ONLINE);
        assertThat(presence.lastSeenAt()).isNotNull();
        assertThat(presence.offlineDeadlineAt())
                .isAfter(Instant.now().plusSeconds(10))
                .isBefore(Instant.now().plus(PresenceRules.DISCONNECT_GRACE).plusSeconds(5));
    }

    @Test
    void closingSessionWithAnotherOpenSessionDoesNotArmDeadline() {
        service.sessionConnected("s1", "u1", "bff:1");
        service.sessionConnected("s2", "u1", "bff:1");

        service.sessionDisconnected("s1", "u1");

        assertThat(service.get("u1").offlineDeadlineAt()).isNull();
    }

    @Test
    void expiryTurnsPlayerOfflineAndPublishesEvent() {
        service.sessionConnected("s1", "u1", "bff:1");
        service.sessionDisconnected("s1", "u1");
        repository.forceDeadlineInThePast("u1");

        service.expireOfflineDeadlines();

        assertThat(service.get("u1").status()).isEqualTo(PresenceStatus.OFFLINE);
        verify(eventGateway).publish(any(PresenceEvent.PlayerWentOfflineEvent.class));
    }

    @Test
    void expiryIsNoOpWhenReconnected() {
        service.sessionConnected("s1", "u1", "bff:1");
        service.sessionDisconnected("s1", "u1");
        repository.forceDeadlineInThePast("u1");
        service.sessionConnected("s2", "u1", "bff:1");

        service.expireOfflineDeadlines();

        assertThat(service.get("u1").status()).isEqualTo(PresenceStatus.ONLINE);
        verify(eventGateway, never()).publish(any(PresenceEvent.PlayerWentOfflineEvent.class));
    }

    @Test
    void resetInstanceSessionsPurgesOnlyThatInstanceAndArmsDeadlines() {
        service.sessionConnected("s1", "u1", "bff:1");
        service.sessionConnected("s2", "u2", "bff:2");

        service.resetInstanceSessions("bff:1", Instant.now().plusSeconds(1));

        assertThat(repository.countSessions("u1")).isZero();
        assertThat(repository.countSessions("u2")).isEqualTo(1);
        assertThat(service.get("u1").offlineDeadlineAt()).isNotNull();
        assertThat(service.get("u2").offlineDeadlineAt()).isNull();
    }

    @Test
    void resetInstanceSessionsKeepsSessionsOpenedAfterStart() {
        service.sessionConnected("s1", "u1", "bff:1");

        service.resetInstanceSessions("bff:1", Instant.now().minusSeconds(1));

        assertThat(repository.countSessions("u1")).isEqualTo(1);
        assertThat(service.get("u1").offlineDeadlineAt()).isNull();
    }

    @Test
    void staleSessionIsPurgedAndArmsOfflineDeadline() {
        service.sessionConnected("s1", "u1", "bff:1");
        repository.ageSession("s1", PresenceRules.SESSION_LEASE_TTL.plusSeconds(10));

        service.expireStaleSessions();

        assertThat(repository.countSessions("u1")).isZero();
        assertThat(service.get("u1").status()).isEqualTo(PresenceStatus.ONLINE);
        assertThat(service.get("u1").offlineDeadlineAt()).isNotNull();

        repository.forceDeadlineInThePast("u1");
        service.expireOfflineDeadlines();

        assertThat(service.get("u1").status()).isEqualTo(PresenceStatus.OFFLINE);
        verify(eventGateway).publish(any(PresenceEvent.PlayerWentOfflineEvent.class));
    }

    @Test
    void renewedSessionSurvivesStaleSweep() {
        service.sessionConnected("s1", "u1", "bff:1");
        repository.ageSession("s1", PresenceRules.SESSION_LEASE_TTL.plusSeconds(10));

        service.renewSessions(List.of("s1"));
        service.expireStaleSessions();

        assertThat(repository.countSessions("u1")).isEqualTo(1);
        assertThat(service.get("u1").status()).isEqualTo(PresenceStatus.ONLINE);
        assertThat(service.get("u1").offlineDeadlineAt()).isNull();
    }

    @Test
    void staleSessionIsKeptWhenAnotherSessionIsAlive() {
        service.sessionConnected("s1", "u1", "bff:1");
        service.sessionConnected("s2", "u1", "bff:1");
        repository.ageSession("s1", PresenceRules.SESSION_LEASE_TTL.plusSeconds(10));

        service.expireStaleSessions();

        assertThat(repository.countSessions("u1")).isEqualTo(1);
        assertThat(service.get("u1").offlineDeadlineAt()).isNull();
    }

    @Test
    void unknownPlayerIsOffline() {
        assertThat(service.get("unknown").status()).isEqualTo(PresenceStatus.OFFLINE);
    }

    private static final class InMemoryPresenceRepository implements PresenceRepositoryPort {

        private final Map<String, PresenceEntry> presences = new HashMap<>();
        private final Map<String, String> sessionOwners = new HashMap<>();
        private final Map<String, String> sessionInstances = new HashMap<>();
        private final Map<String, Instant> sessionConnectedAt = new HashMap<>();
        private final Map<String, Instant> sessionLastSeenAt = new HashMap<>();

        void forceDeadlineInThePast(String userId) {
            presences.computeIfPresent(userId, (id, presence) ->
                    presence.toBuilder().offlineDeadlineAt(Instant.now().minusSeconds(1)).build());
        }

        void ageSession(String sessionId, java.time.Duration age) {
            sessionLastSeenAt.computeIfPresent(sessionId, (id, seen) -> Instant.now().minus(age));
        }

        @Override
        public PresenceEntry save(PresenceEntry presence) {
            presences.put(presence.userId(), presence);
            return presence;
        }

        @Override
        public PresenceEntry nextVersion(String userId) {
            PresenceEntry next = presences.get(userId).toBuilder().version(presences.get(userId).version() + 1).build();
            presences.put(userId, next);
            return next;
        }

        @Override
        public Optional<PresenceEntry> findById(String userId) {
            return Optional.ofNullable(presences.get(userId));
        }

        @Override
        public List<PresenceEntry> findByGameId(String gameId) {
            return presences.values().stream().filter(presence -> gameId.equals(presence.gameId())).toList();
        }

        @Override
        public void addSession(String sessionId, String userId, String instanceId) {
            Instant now = Instant.now();
            sessionOwners.put(sessionId, userId);
            sessionInstances.put(sessionId, instanceId);
            sessionConnectedAt.put(sessionId, now);
            sessionLastSeenAt.put(sessionId, now);
        }

        @Override
        public void removeSession(String sessionId) {
            sessionOwners.remove(sessionId);
            sessionInstances.remove(sessionId);
            sessionConnectedAt.remove(sessionId);
            sessionLastSeenAt.remove(sessionId);
        }

        @Override
        public long countSessions(String userId) {
            return sessionOwners.values().stream().filter(userId::equals).count();
        }

        @Override
        public void touchSessions(List<String> sessionIds, Instant now) {
            sessionIds.forEach(sessionId -> sessionLastSeenAt.computeIfPresent(sessionId, (id, seen) -> now));
        }

        @Override
        public List<String> findStaleSessionUserIds(Instant before) {
            return sessionLastSeenAt.entrySet().stream()
                    .filter(entry -> entry.getValue().isBefore(before))
                    .map(entry -> sessionOwners.get(entry.getKey()))
                    .filter(Objects::nonNull)
                    .distinct()
                    .toList();
        }

        @Override
        public void deleteStaleSessions(Instant before) {
            List<String> staleSessions = sessionLastSeenAt.entrySet().stream()
                    .filter(entry -> entry.getValue().isBefore(before))
                    .map(Map.Entry::getKey)
                    .toList();
            staleSessions.forEach(this::removeSession);
        }

        @Override
        public List<String> userIdsByInstanceBefore(String instanceId, Instant before) {
            return sessionInstances.entrySet().stream()
                    .filter(entry -> instanceId.equals(entry.getValue()))
                    .filter(entry -> sessionConnectedAt.get(entry.getKey()).isBefore(before))
                    .map(entry -> sessionOwners.get(entry.getKey()))
                    .distinct()
                    .toList();
        }

        @Override
        public void deleteSessionsByInstanceBefore(String instanceId, Instant before) {
            List<String> sessionIds = sessionInstances.entrySet().stream()
                    .filter(entry -> instanceId.equals(entry.getValue()))
                    .filter(entry -> sessionConnectedAt.get(entry.getKey()).isBefore(before))
                    .map(Map.Entry::getKey)
                    .toList();
            sessionIds.forEach(this::removeSession);
        }

        @Override
        public List<PresenceEntry> findDueOffline(Instant now) {
            return presences.values().stream()
                    .filter(presence -> presence.online())
                    .filter(presence -> presence.offlineDeadlineAt() != null
                            && !presence.offlineDeadlineAt().isAfter(now))
                    .filter(presence -> countSessions(presence.userId()) == 0)
                    .toList();
        }

        @Override
        public boolean markOffline(String userId, Instant now) {
            PresenceEntry presence = presences.get(userId);
            if (presence == null
                    || !presence.online()
                    || presence.offlineDeadlineAt() == null
                    || presence.offlineDeadlineAt().isAfter(now)
                    || countSessions(userId) > 0) {
                return false;
            }
            presences.put(userId, presence.toBuilder()
                    .online(false)
                    .offlineDeadlineAt(null)
                    .build());
            return true;
        }
    }
}
