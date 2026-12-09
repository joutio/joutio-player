package com.joutio.player.domain.aggregate;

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
        fixture.givenNoPriorActivity()
                .when(PlayerBlockCommand.BlockPlayerCommand.of(ONE, TWO, NOW))
                .expectEvents(new PlayerBlockEvent.PlayerBlockedEvent(ONE, TWO, NOW));
        fixture.given(new PlayerBlockEvent.PlayerBlockedEvent(ONE, TWO, NOW))
                .when(PlayerBlockCommand.BlockPlayerCommand.of(ONE, TWO, NOW))
                .expectNoEvents();
    }

    @Test
    void undo_once_thenAgain() {
        fixture.given(new PlayerBlockEvent.PlayerBlockedEvent(ONE, TWO, NOW))
                .when(PlayerBlockCommand.UnblockPlayerCommand.of(ONE, TWO, NOW))
                .expectEvents(new PlayerBlockEvent.PlayerUnblockedEvent(ONE, TWO, NOW));
        fixture.given(new PlayerBlockEvent.PlayerBlockedEvent(ONE, TWO, NOW), new PlayerBlockEvent.PlayerUnblockedEvent(ONE, TWO, NOW))
                .when(PlayerBlockCommand.UnblockPlayerCommand.of(ONE, TWO, NOW))
                .expectNoEvents();
        fixture.given(new PlayerBlockEvent.PlayerBlockedEvent(ONE, TWO, NOW), new PlayerBlockEvent.PlayerUnblockedEvent(ONE, TWO, NOW))
                .when(PlayerBlockCommand.BlockPlayerCommand.of(ONE, TWO, NOW))
                .expectEvents(new PlayerBlockEvent.PlayerBlockedEvent(ONE, TWO, NOW));
    }

    @Test
    void undo_withoutPrior_isANoOp() {
        fixture.givenNoPriorActivity()
                .when(PlayerBlockCommand.UnblockPlayerCommand.of(ONE, TWO, NOW))
                .expectNoEvents();
    }

    @Test
    void self_isRejected() {
        fixture.givenNoPriorActivity()
                .when(PlayerBlockCommand.BlockPlayerCommand.of(ONE, ONE, NOW))
                .expectException(PlayerRelationProblems.CannotBlockSelfProblem.class);
    }
}
