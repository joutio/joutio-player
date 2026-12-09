package com.joutio.player.domain.aggregate;

import com.joutio.player.domain.command.PlayerPresenceCommand;
import com.joutio.player.domain.event.PlayerPresenceEvent;
import com.joutio.player.domain.identifier.GameIdentifier;
import com.joutio.player.domain.identifier.PlayerIdentifier;
import org.axonframework.test.aggregate.AggregateTestFixture;
import org.junit.jupiter.api.Test;

import java.time.Instant;

class PlayerPresenceAggregateTest {

    private static final Instant NOW = Instant.parse("2026-12-09T10:00:00Z");
    private static final PlayerIdentifier PLAYER = new PlayerIdentifier("player-1");
    private static final GameIdentifier GAME = new GameIdentifier("game-1");

    private final AggregateTestFixture<PlayerPresenceAggregate> fixture =
            new AggregateTestFixture<>(PlayerPresenceAggregate.class);

    @Test
    void online_putsThePlayerOnline() {
        fixture.givenNoPriorActivity()
                .when(PlayerPresenceCommand.MarkPlayerOnlineCommand.of(PLAYER, NOW))
                .expectEvents(new PlayerPresenceEvent.PlayerWentOnlineEvent(PLAYER, NOW));
    }

    @Test
    void online_whenOnline_isANoOp() {
        fixture.given(online())
                .when(PlayerPresenceCommand.MarkPlayerOnlineCommand.of(PLAYER, NOW))
                .expectNoEvents();
    }

    @Test
    void online_whenInGame_keepsTheGame() {
        fixture.given(online(), inGame())
                .when(PlayerPresenceCommand.MarkPlayerOnlineCommand.of(PLAYER, NOW))
                .expectNoEvents();
    }

    @Test
    void offline_putsThePlayerOffline() {
        fixture.given(online())
                .when(PlayerPresenceCommand.MarkPlayerOfflineCommand.of(PLAYER, NOW))
                .expectEvents(new PlayerPresenceEvent.PlayerWentOfflineEvent(PLAYER, NOW));
    }

    @Test
    void offline_whenInGame_putsThePlayerOffline() {
        fixture.given(online(), inGame())
                .when(PlayerPresenceCommand.MarkPlayerOfflineCommand.of(PLAYER, NOW))
                .expectEvents(new PlayerPresenceEvent.PlayerWentOfflineEvent(PLAYER, NOW));
    }

    @Test
    void offline_whenOffline_isANoOp() {
        fixture.givenNoPriorActivity()
                .when(PlayerPresenceCommand.MarkPlayerOfflineCommand.of(PLAYER, NOW))
                .expectNoEvents();
    }

    @Test
    void inGame_whileOnline_putsThePlayerInGame() {
        fixture.given(online())
                .when(PlayerPresenceCommand.MarkPlayerInGameCommand.of(PLAYER, GAME, NOW))
                .expectEvents(inGame());
    }

    @Test
    void inGame_whileOffline_isANoOp() {
        fixture.givenNoPriorActivity()
                .when(PlayerPresenceCommand.MarkPlayerInGameCommand.of(PLAYER, GAME, NOW))
                .expectNoEvents();
    }

    @Test
    void inGame_sameGame_isANoOp() {
        fixture.given(online(), inGame())
                .when(PlayerPresenceCommand.MarkPlayerInGameCommand.of(PLAYER, GAME, NOW))
                .expectNoEvents();
    }

    @Test
    void outOfGame_takesThePlayerOutOfTheGame() {
        fixture.given(online(), inGame())
                .when(PlayerPresenceCommand.MarkPlayerOutOfGameCommand.of(PLAYER, GAME, NOW))
                .expectEvents(new PlayerPresenceEvent.PlayerWentOutOfGameEvent(PLAYER, GAME, NOW));
    }

    @Test
    void outOfGame_otherGame_isANoOp() {
        fixture.given(online(), inGame())
                .when(PlayerPresenceCommand.MarkPlayerOutOfGameCommand.of(PLAYER, new GameIdentifier("game-2"), NOW))
                .expectNoEvents();
    }

    @Test
    void outOfGame_afterGoingOffline_isANoOp() {
        fixture.given(online(), inGame(), new PlayerPresenceEvent.PlayerWentOfflineEvent(PLAYER, NOW))
                .when(PlayerPresenceCommand.MarkPlayerOutOfGameCommand.of(PLAYER, GAME, NOW))
                .expectNoEvents();
    }

    private static PlayerPresenceEvent.PlayerWentOnlineEvent online() {
        return new PlayerPresenceEvent.PlayerWentOnlineEvent(PLAYER, NOW);
    }

    private static PlayerPresenceEvent.PlayerWentInGameEvent inGame() {
        return new PlayerPresenceEvent.PlayerWentInGameEvent(PLAYER, GAME, NOW);
    }
}
