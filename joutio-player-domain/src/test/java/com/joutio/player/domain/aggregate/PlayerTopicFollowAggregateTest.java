package com.joutio.player.domain.aggregate;

import com.joutio.player.domain.command.PlayerTopicFollowCommand;
import com.joutio.player.domain.event.PlayerTopicFollowEvent;
import com.joutio.player.domain.identifier.PlayerIdentifier;
import com.joutio.player.domain.identifier.TopicIdentifier;
import org.axonframework.test.aggregate.AggregateTestFixture;
import org.junit.jupiter.api.Test;

import java.time.Instant;

class PlayerTopicFollowAggregateTest {

    private static final Instant NOW = Instant.parse("2026-12-09T10:00:00Z");
    private static final PlayerIdentifier PLAYER = new PlayerIdentifier("player-1");
    private static final TopicIdentifier TOPIC = new TopicIdentifier("topic-1");

    private final AggregateTestFixture<PlayerTopicFollowAggregate> fixture =
            new AggregateTestFixture<>(PlayerTopicFollowAggregate.class);

    @Test
    void follow_once() {
        fixture.givenNoPriorActivity()
                .when(PlayerTopicFollowCommand.FollowTopicCommand.of(PLAYER, TOPIC, NOW))
                .expectEvents(new PlayerTopicFollowEvent.TopicFollowedEvent(PLAYER, TOPIC, NOW));
        fixture.given(new PlayerTopicFollowEvent.TopicFollowedEvent(PLAYER, TOPIC, NOW))
                .when(PlayerTopicFollowCommand.FollowTopicCommand.of(PLAYER, TOPIC, NOW))
                .expectNoEvents();
    }

    @Test
    void unfollow_once() {
        fixture.given(new PlayerTopicFollowEvent.TopicFollowedEvent(PLAYER, TOPIC, NOW))
                .when(PlayerTopicFollowCommand.UnfollowTopicCommand.of(PLAYER, TOPIC, NOW))
                .expectEvents(new PlayerTopicFollowEvent.TopicUnfollowedEvent(PLAYER, TOPIC, NOW));
        fixture.givenNoPriorActivity()
                .when(PlayerTopicFollowCommand.UnfollowTopicCommand.of(PLAYER, TOPIC, NOW))
                .expectNoEvents();
    }
}
