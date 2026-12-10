package com.joutio.player.application.projection;

import com.joutio.player.domain.event.PlayerPresenceEvent;
import com.joutio.player.domain.identifier.GameIdentifier;
import com.joutio.player.domain.identifier.PlayerIdentifier;
import com.joutio.player.domain.model.PlayerPresenceStatus;
import com.joutio.player.domain.port.out.PlayerPresenceRepositoryPort;
import com.joutio.player.domain.query.PlayerPresence;
import org.axonframework.queryhandling.QueryUpdateEmitter;
import org.junit.jupiter.api.Test;

import java.time.Instant;
import java.util.Optional;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class PlayerPresenceProjectionTest {

    private static final Instant NOW = Instant.parse("2026-12-09T10:00:00Z");
    private static final PlayerIdentifier PLAYER = new PlayerIdentifier("player-1");
    private static final GameIdentifier GAME = new GameIdentifier("game-1");

    private final PlayerPresenceRepositoryPort presences = mock(PlayerPresenceRepositoryPort.class);
    private final QueryUpdateEmitter emitter = mock(QueryUpdateEmitter.class);
    private final PlayerPresenceProjection projection = new PlayerPresenceProjection(presences, emitter);

    @Test
    void inGame_keepsTheGame_andPushesThePresence() {
        when(presences.find(PLAYER)).thenReturn(Optional.of(new PlayerPresence(PLAYER, PlayerPresenceStatus.ONLINE,
                NOW, 1)));

        projection.on(new PlayerPresenceEvent.PlayerWentInGameEvent(PLAYER, GAME, NOW), 3);

        verify(presences).save(new PlayerPresence(PLAYER, PlayerPresenceStatus.IN_GAME, NOW, 3), GAME);
        verify(emitter).emit(eq(com.joutio.player.domain.query.PlayerPresenceQuery.GetPresenceQuery.class), any(),
                eq(new PlayerPresence(PLAYER, PlayerPresenceStatus.IN_GAME, NOW, 3)));
    }

    @Test
    void firstConnection_startsFromOffline() {
        when(presences.find(PLAYER)).thenReturn(Optional.empty());

        projection.on(new PlayerPresenceEvent.PlayerWentOnlineEvent(PLAYER, NOW), 1);

        verify(presences).save(new PlayerPresence(PLAYER, PlayerPresenceStatus.ONLINE, NOW, 1), null);
    }
}
