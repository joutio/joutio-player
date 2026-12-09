package com.joutio.player.domain.aggregate;

import com.joutio.player.domain.command.PlayerPresenceCommand;
import com.joutio.player.domain.event.PlayerPresenceEvent;
import com.joutio.player.domain.identifier.GameIdentifier;
import com.joutio.player.domain.identifier.PlayerIdentifier;
import com.joutio.player.domain.identifier.PlayerConnectionIdentifier;
import org.axonframework.test.aggregate.AggregateTestFixture;
import org.junit.jupiter.api.Test;

import java.time.Instant;

class PlayerPresenceAggregateTest {

    private static final Instant NOW = Instant.parse("2026-12-09T10:00:00Z");
    private static final PlayerIdentifier PLAYER = new PlayerIdentifier("player-1");
    private static final PlayerConnectionIdentifier WEB = new PlayerConnectionIdentifier("connection-web");
    private static final PlayerConnectionIdentifier MOBILE = new PlayerConnectionIdentifier("connection-mobile");
    private static final GameIdentifier GAME = new GameIdentifier("game-1");

    private final AggregateTestFixture<PlayerPresenceAggregate> fixture =
            new AggregateTestFixture<>(PlayerPresenceAggregate.class);

    @Test
    void firstSession_putsThePlayerOnline() {
        fixture.givenNoPriorActivity()
                .when(PlayerPresenceCommand.ConnectPlayerCommand.of(PLAYER, WEB, NOW))
                .expectEvents(
                        new PlayerPresenceEvent.PlayerConnectedEvent(PLAYER, WEB, NOW),
                        new PlayerPresenceEvent.PlayerWentOnlineEvent(PLAYER, NOW));
    }

    @Test
    void secondSession_keepsTheStatus() {
        fixture.given(connected(WEB), online())
                .when(PlayerPresenceCommand.ConnectPlayerCommand.of(PLAYER, MOBILE, NOW))
                .expectEvents(new PlayerPresenceEvent.PlayerConnectedEvent(PLAYER, MOBILE, NOW));
    }

    @Test
    void knownSession_isANoOp() {
        fixture.given(connected(WEB), online())
                .when(PlayerPresenceCommand.ConnectPlayerCommand.of(PLAYER, WEB, NOW))
                .expectNoEvents();
    }

    @Test
    void lastSessionClosed_putsThePlayerOffline() {
        fixture.given(connected(WEB), online())
                .when(PlayerPresenceCommand.DisconnectPlayerCommand.of(PLAYER, WEB, NOW))
                .expectEvents(
                        new PlayerPresenceEvent.PlayerDisconnectedEvent(PLAYER, WEB, NOW),
                        new PlayerPresenceEvent.PlayerWentOfflineEvent(PLAYER, NOW));
    }

    @Test
    void anotherSessionOpen_keepsThePlayerOnline() {
        fixture.given(connected(WEB), online(), connected(MOBILE))
                .when(PlayerPresenceCommand.DisconnectPlayerCommand.of(PLAYER, WEB, NOW))
                .expectEvents(new PlayerPresenceEvent.PlayerDisconnectedEvent(PLAYER, WEB, NOW));
    }

    @Test
    void unknownSession_isANoOp() {
        fixture.givenNoPriorActivity()
                .when(PlayerPresenceCommand.DisconnectPlayerCommand.of(PLAYER, WEB, NOW))
                .expectNoEvents();
    }

    @Test
    void gameStarted_whileOnline_putsThePlayerInGame() {
        fixture.given(connected(WEB), online())
                .when(PlayerPresenceCommand.StartPlayerGameCommand.of(PLAYER, GAME, NOW))
                .expectEvents(new PlayerPresenceEvent.PlayerWentInGameEvent(PLAYER, GAME, NOW));
    }

    @Test
    void gameStarted_whileOffline_isANoOp() {
        fixture.givenNoPriorActivity()
                .when(PlayerPresenceCommand.StartPlayerGameCommand.of(PLAYER, GAME, NOW))
                .expectNoEvents();
    }

    @Test
    void gameEnded_takesThePlayerOutOfTheGame() {
        fixture.given(connected(WEB), online(), new PlayerPresenceEvent.PlayerWentInGameEvent(PLAYER, GAME, NOW))
                .when(PlayerPresenceCommand.EndPlayerGameCommand.of(PLAYER, GAME, NOW))
                .expectEvents(new PlayerPresenceEvent.PlayerWentOutOfGameEvent(PLAYER, GAME, NOW));
    }

    @Test
    void otherGameEnded_isANoOp() {
        fixture.given(connected(WEB), online(), new PlayerPresenceEvent.PlayerWentInGameEvent(PLAYER, GAME, NOW))
                .when(PlayerPresenceCommand.EndPlayerGameCommand.of(PLAYER, new GameIdentifier("game-2"), NOW))
                .expectNoEvents();
    }

    private static PlayerPresenceEvent.PlayerConnectedEvent connected(PlayerConnectionIdentifier connection) {
        return new PlayerPresenceEvent.PlayerConnectedEvent(PLAYER, connection, NOW);
    }

    private static PlayerPresenceEvent.PlayerWentOnlineEvent online() {
        return new PlayerPresenceEvent.PlayerWentOnlineEvent(PLAYER, NOW);
    }
}
