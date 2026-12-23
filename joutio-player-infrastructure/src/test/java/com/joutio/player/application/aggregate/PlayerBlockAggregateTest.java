package com.joutio.player.application.aggregate;

import com.joutio.player.domain.command.PlayerBlockCommand;
import com.joutio.player.domain.event.PlayerBlockEvent;
import com.joutio.player.domain.exception.PlayerRelationProblems;
import com.joutio.player.domain.identifier.PlayerIdentifier;
import org.axonframework.test.aggregate.AggregateTestFixture;
import org.junit.jupiter.api.Test;

import java.time.Instant;

class PlayerBlockAggregateTest {

    private static final Instant NOW = Instant.parse("2026-12-09T10:00:00Z");
    private static final PlayerIdentifier ONE = new PlayerIdentifier("player-1");
    private static final PlayerIdentifier TWO = new PlayerIdentifier("player-2");

    private final AggregateTestFixture<PlayerBlockAggregate> fixture = new AggregateTestFixture<>(PlayerBlockAggregate.class);

    @Test
    void block_once() {
        fixture.givenCurrentTime(NOW)
                .when(PlayerBlockCommand.BlockPlayerCommand.of(ONE, TWO))
                .expectEvents(new PlayerBlockEvent.PlayerBlockedEvent(ONE, TWO, NOW));
        fixture.givenCurrentTime(NOW).andGiven(new PlayerBlockEvent.PlayerBlockedEvent(ONE, TWO, NOW))
                .when(PlayerBlockCommand.BlockPlayerCommand.of(ONE, TWO))
                .expectNoEvents();
    }

    @Test
    void undo_once_thenAgain() {
        fixture.givenCurrentTime(NOW).andGiven(new PlayerBlockEvent.PlayerBlockedEvent(ONE, TWO, NOW))
                .when(PlayerBlockCommand.UnblockPlayerCommand.of(ONE, TWO))
                .expectEvents(new PlayerBlockEvent.PlayerUnblockedEvent(ONE, TWO, NOW));
        fixture.givenCurrentTime(NOW).andGiven(new PlayerBlockEvent.PlayerBlockedEvent(ONE, TWO, NOW), new PlayerBlockEvent.PlayerUnblockedEvent(ONE, TWO, NOW))
                .when(PlayerBlockCommand.UnblockPlayerCommand.of(ONE, TWO))
                .expectNoEvents();
        fixture.givenCurrentTime(NOW).andGiven(new PlayerBlockEvent.PlayerBlockedEvent(ONE, TWO, NOW), new PlayerBlockEvent.PlayerUnblockedEvent(ONE, TWO, NOW))
                .when(PlayerBlockCommand.BlockPlayerCommand.of(ONE, TWO))
                .expectEvents(new PlayerBlockEvent.PlayerBlockedEvent(ONE, TWO, NOW));
    }

    @Test
    void undo_withoutPrior_isANoOp() {
        fixture.givenCurrentTime(NOW)
                .when(PlayerBlockCommand.UnblockPlayerCommand.of(ONE, TWO))
                .expectNoEvents();
    }

    @Test
    void self_isRejected() {
        fixture.givenCurrentTime(NOW)
                .when(PlayerBlockCommand.BlockPlayerCommand.of(ONE, ONE))
                .expectException(PlayerRelationProblems.CannotBlockSelfProblem.class);
    }
}
