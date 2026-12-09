package com.joutio.player.domain.aggregate;

import com.joutio.player.domain.command.PlayerFollowCommand;
import com.joutio.player.domain.event.PlayerFollowEvent;
import com.joutio.player.domain.exception.PlayerRelationProblems;
import com.joutio.player.domain.identifier.PlayerIdentifier;
import org.axonframework.test.aggregate.AggregateTestFixture;
import org.junit.jupiter.api.Test;

import java.time.Instant;

class PlayerFollowAggregateTest {

    private static final Instant NOW = Instant.parse("2026-12-09T10:00:00Z");
    private static final PlayerIdentifier ONE = new PlayerIdentifier("player-1");
    private static final PlayerIdentifier TWO = new PlayerIdentifier("player-2");

    private final AggregateTestFixture<PlayerFollowAggregate> fixture = new AggregateTestFixture<>(PlayerFollowAggregate.class);

    @Test
    void follow_once() {
        fixture.givenNoPriorActivity()
                .when(PlayerFollowCommand.FollowPlayerCommand.of(ONE, TWO, NOW))
                .expectEvents(new PlayerFollowEvent.PlayerFollowedEvent(ONE, TWO, NOW));
        fixture.given(new PlayerFollowEvent.PlayerFollowedEvent(ONE, TWO, NOW))
                .when(PlayerFollowCommand.FollowPlayerCommand.of(ONE, TWO, NOW))
                .expectNoEvents();
    }

    @Test
    void undo_once_thenAgain() {
        fixture.given(new PlayerFollowEvent.PlayerFollowedEvent(ONE, TWO, NOW))
                .when(PlayerFollowCommand.UnfollowPlayerCommand.of(ONE, TWO, NOW))
                .expectEvents(new PlayerFollowEvent.PlayerUnfollowedEvent(ONE, TWO, NOW));
        fixture.given(new PlayerFollowEvent.PlayerFollowedEvent(ONE, TWO, NOW), new PlayerFollowEvent.PlayerUnfollowedEvent(ONE, TWO, NOW))
                .when(PlayerFollowCommand.UnfollowPlayerCommand.of(ONE, TWO, NOW))
                .expectNoEvents();
        fixture.given(new PlayerFollowEvent.PlayerFollowedEvent(ONE, TWO, NOW), new PlayerFollowEvent.PlayerUnfollowedEvent(ONE, TWO, NOW))
                .when(PlayerFollowCommand.FollowPlayerCommand.of(ONE, TWO, NOW))
                .expectEvents(new PlayerFollowEvent.PlayerFollowedEvent(ONE, TWO, NOW));
    }

    @Test
    void undo_withoutPrior_isANoOp() {
        fixture.givenNoPriorActivity()
                .when(PlayerFollowCommand.UnfollowPlayerCommand.of(ONE, TWO, NOW))
                .expectNoEvents();
    }

    @Test
    void self_isRejected() {
        fixture.givenNoPriorActivity()
                .when(PlayerFollowCommand.FollowPlayerCommand.of(ONE, ONE, NOW))
                .expectException(PlayerRelationProblems.CannotFollowSelfProblem.class);
    }
}
