package com.joutio.player.domain.aggregate;

import com.joutio.player.domain.command.PlayerPopularityCommand.CountFollowedPlayerCommand;
import com.joutio.player.domain.command.PlayerPopularityCommand.CountPlayerFollowerCommand;
import com.joutio.player.domain.event.PlayerPopularityEvent.PlayerPopularityChangedEvent;
import com.joutio.player.domain.event.PlayerPopularityEvent.Source;
import org.axonframework.test.aggregate.AggregateTestFixture;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.time.Instant;

class PlayerPopularityAggregateTest {

    private static final Instant AT = Instant.parse("2026-12-01T10:00:00Z");

    private AggregateTestFixture<PlayerPopularityAggregate> fixture;

    @BeforeEach
    void setUp() {
        fixture = new AggregateTestFixture<>(PlayerPopularityAggregate.class);
    }

    @Test
    void counts_a_follower_once() {
        fixture.givenNoPriorActivity()
                .when(CountPlayerFollowerCommand.of("u1", "u2", true, AT))
                .expectEvents(new PlayerPopularityChangedEvent("u1", Source.FOLLOWER, "u2", true, 1, 0, AT));
        fixture.given(new PlayerPopularityChangedEvent("u1", Source.FOLLOWER, "u2", true, 1, 0, AT))
                .when(CountPlayerFollowerCommand.of("u1", "u2", true, AT))
                .expectNoEvents();
    }

    @Test
    void uncounts_and_keeps_the_other_side() {
        fixture.given(new PlayerPopularityChangedEvent("u1", Source.FOLLOWER, "u2", true, 1, 0, AT),
                        new PlayerPopularityChangedEvent("u1", Source.FOLLOWING, "u3", true, 1, 1, AT))
                .when(CountFollowedPlayerCommand.of("u1", "u3", false, AT))
                .expectEvents(new PlayerPopularityChangedEvent("u1", Source.FOLLOWING, "u3", false, 1, 0, AT));
        fixture.givenNoPriorActivity()
                .when(CountFollowedPlayerCommand.of("u1", "u3", false, AT))
                .expectNoEvents();
    }
}
