package com.joutio.player.application.aggregate;

import com.joutio.player.application.port.out.PlayerBlocksPort;
import com.joutio.player.domain.command.PlayerFollowCommand;
import com.joutio.player.domain.event.PlayerFollowEvent;
import com.joutio.player.domain.exception.PlayerRelationProblems;
import com.joutio.player.domain.identifier.PlayerIdentifier;
import org.axonframework.test.aggregate.AggregateTestFixture;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.time.Instant;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

class PlayerFollowAggregateTest {

    private static final Instant NOW = Instant.parse("2026-12-09T10:00:00Z");
    private static final PlayerIdentifier ONE = new PlayerIdentifier("player-1");
    private static final PlayerIdentifier TWO = new PlayerIdentifier("player-2");

    private final Set<List<PlayerIdentifier>> blocked = new HashSet<>();
    private final AggregateTestFixture<PlayerFollowAggregate> fixture = new AggregateTestFixture<>(PlayerFollowAggregate.class);

    @BeforeEach
    void setUp() {
        fixture.registerInjectableResource(
                (PlayerBlocksPort) (blocker, target) -> blocked.contains(List.of(blocker, target)));
    }

    @Test
    void follow_once() {
        fixture.givenCurrentTime(NOW)
                .when(PlayerFollowCommand.FollowPlayerCommand.of(ONE, TWO))
                .expectEvents(new PlayerFollowEvent.PlayerFollowedEvent(ONE, TWO, NOW));
        fixture.givenCurrentTime(NOW).andGiven(new PlayerFollowEvent.PlayerFollowedEvent(ONE, TWO, NOW))
                .when(PlayerFollowCommand.FollowPlayerCommand.of(ONE, TWO))
                .expectNoEvents();
    }

    @Test
    void undo_once_thenAgain() {
        fixture.givenCurrentTime(NOW).andGiven(new PlayerFollowEvent.PlayerFollowedEvent(ONE, TWO, NOW))
                .when(PlayerFollowCommand.UnfollowPlayerCommand.of(ONE, TWO))
                .expectEvents(new PlayerFollowEvent.PlayerUnfollowedEvent(ONE, TWO, NOW));
        fixture.givenCurrentTime(NOW).andGiven(new PlayerFollowEvent.PlayerFollowedEvent(ONE, TWO, NOW), new PlayerFollowEvent.PlayerUnfollowedEvent(ONE, TWO, NOW))
                .when(PlayerFollowCommand.UnfollowPlayerCommand.of(ONE, TWO))
                .expectNoEvents();
        fixture.givenCurrentTime(NOW).andGiven(new PlayerFollowEvent.PlayerFollowedEvent(ONE, TWO, NOW), new PlayerFollowEvent.PlayerUnfollowedEvent(ONE, TWO, NOW))
                .when(PlayerFollowCommand.FollowPlayerCommand.of(ONE, TWO))
                .expectEvents(new PlayerFollowEvent.PlayerFollowedEvent(ONE, TWO, NOW));
    }

    @Test
    void undo_withoutPrior_isANoOp() {
        fixture.givenCurrentTime(NOW)
                .when(PlayerFollowCommand.UnfollowPlayerCommand.of(ONE, TWO))
                .expectNoEvents();
    }

    @Test
    void self_isRejected() {
        fixture.givenCurrentTime(NOW)
                .when(PlayerFollowCommand.FollowPlayerCommand.of(ONE, ONE))
                .expectException(PlayerRelationProblems.CannotFollowSelfProblem.class);
    }

    @Test
    void follow_whenTheFollowedBlocksTheFollower_isRefusedGenerically() {
        blocked.add(List.of(TWO, ONE));

        fixture.givenCurrentTime(NOW)
                .when(PlayerFollowCommand.FollowPlayerCommand.of(ONE, TWO))
                .expectException(PlayerRelationProblems.PlayerUnavailableProblem.class);
    }

    @Test
    void follow_whenTheFollowerBlocksTheFollowed_isRefusedGenerically() {
        blocked.add(List.of(ONE, TWO));

        fixture.givenCurrentTime(NOW)
                .when(PlayerFollowCommand.FollowPlayerCommand.of(ONE, TWO))
                .expectException(PlayerRelationProblems.PlayerUnavailableProblem.class);
    }
}
