package com.joutio.player.application.aggregate;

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
        fixture.givenCurrentTime(NOW)
                .when(PlayerTopicFollowCommand.FollowTopicCommand.of(PLAYER, TOPIC))
                .expectEvents(new PlayerTopicFollowEvent.TopicFollowedEvent(PLAYER, TOPIC, NOW));
        fixture.givenCurrentTime(NOW).andGiven(new PlayerTopicFollowEvent.TopicFollowedEvent(PLAYER, TOPIC, NOW))
                .when(PlayerTopicFollowCommand.FollowTopicCommand.of(PLAYER, TOPIC))
                .expectNoEvents();
    }

    @Test
    void unfollow_once() {
        fixture.givenCurrentTime(NOW).andGiven(new PlayerTopicFollowEvent.TopicFollowedEvent(PLAYER, TOPIC, NOW))
                .when(PlayerTopicFollowCommand.UnfollowTopicCommand.of(PLAYER, TOPIC))
                .expectEvents(new PlayerTopicFollowEvent.TopicUnfollowedEvent(PLAYER, TOPIC, NOW));
        fixture.givenCurrentTime(NOW)
                .when(PlayerTopicFollowCommand.UnfollowTopicCommand.of(PLAYER, TOPIC))
                .expectNoEvents();
    }
}
