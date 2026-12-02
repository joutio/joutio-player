package com.joutio.player.domain.aggregate;

import com.joutio.player.domain.command.PlayerFollowCommand.FollowPlayerCommand;
import com.joutio.player.domain.command.PlayerFollowCommand.UnfollowPlayerCommand;
import com.joutio.player.domain.event.PlayerFollowEvent.PlayerFollowedEvent;
import com.joutio.player.domain.event.PlayerFollowEvent.PlayerUnfollowedEvent;
import com.joutio.player.domain.exception.RelationProblems;
import org.axonframework.test.aggregate.AggregateTestFixture;
import org.axonframework.test.matchers.Matchers;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.time.Instant;

import static org.axonframework.test.matchers.Matchers.exactSequenceOf;
import static org.axonframework.test.matchers.Matchers.messageWithPayload;

class PlayerFollowAggregateTest {

    private static final Instant AT = Instant.parse("2026-12-01T10:00:00Z");

    private AggregateTestFixture<PlayerFollowAggregate> fixture;

    @BeforeEach
    void setUp() {
        fixture = new AggregateTestFixture<>(PlayerFollowAggregate.class);
    }

    @Test
    void follows_once() {
        fixture.givenNoPriorActivity()
                .when(FollowPlayerCommand.of("u1", "u2"))
                .expectEventsMatching(exactSequenceOf(messageWithPayload(Matchers.matches(event ->
                        event instanceof PlayerFollowedEvent done
                                && done.followerId().equals("u1") && done.followedId().equals("u2"))),
                        Matchers.andNoMore()));
        fixture.given(new PlayerFollowedEvent("u1", "u2", AT))
                .when(FollowPlayerCommand.of("u1", "u2"))
                .expectNoEvents();
    }

    @Test
    void unfollows_once_and_follows_again() {
        fixture.given(new PlayerFollowedEvent("u1", "u2", AT))
                .when(UnfollowPlayerCommand.of("u1", "u2"))
                .expectEventsMatching(exactSequenceOf(messageWithPayload(Matchers.matches(event ->
                        event instanceof PlayerUnfollowedEvent)), Matchers.andNoMore()));
        fixture.given(new PlayerFollowedEvent("u1", "u2", AT), new PlayerUnfollowedEvent("u1", "u2", AT))
                .when(UnfollowPlayerCommand.of("u1", "u2"))
                .expectNoEvents();
        fixture.given(new PlayerFollowedEvent("u1", "u2", AT), new PlayerUnfollowedEvent("u1", "u2", AT))
                .when(FollowPlayerCommand.of("u1", "u2"))
                .expectEventsMatching(exactSequenceOf(messageWithPayload(Matchers.matches(event ->
                        event instanceof PlayerFollowedEvent)), Matchers.andNoMore()));
    }

    @Test
    void unfollows_without_prior_follows_does_nothing() {
        fixture.givenNoPriorActivity()
                .when(UnfollowPlayerCommand.of("u1", "u2"))
                .expectNoEvents();
    }

    @Test
    void refuses_self() {
        fixture.givenNoPriorActivity()
                .when(FollowPlayerCommand.of("u1", "u1"))
                .expectException(RelationProblems.CannotFollowSelfProblem.class);
    }
}
