package com.joutio.player.domain.aggregate;

import com.joutio.player.domain.command.PlayerBlockCommand.BlockPlayerCommand;
import com.joutio.player.domain.command.PlayerBlockCommand.UnblockPlayerCommand;
import com.joutio.player.domain.event.PlayerBlockEvent.PlayerBlockedEvent;
import com.joutio.player.domain.event.PlayerBlockEvent.PlayerUnblockedEvent;
import com.joutio.player.domain.exception.RelationProblems;
import org.axonframework.test.aggregate.AggregateTestFixture;
import org.axonframework.test.matchers.Matchers;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.time.Instant;

import static org.axonframework.test.matchers.Matchers.exactSequenceOf;
import static org.axonframework.test.matchers.Matchers.messageWithPayload;

class PlayerBlockAggregateTest {

    private static final Instant AT = Instant.parse("2026-12-01T10:00:00Z");

    private AggregateTestFixture<PlayerBlockAggregate> fixture;

    @BeforeEach
    void setUp() {
        fixture = new AggregateTestFixture<>(PlayerBlockAggregate.class);
    }

    @Test
    void blocks_once() {
        fixture.givenNoPriorActivity()
                .when(BlockPlayerCommand.of("u1", "u2"))
                .expectEventsMatching(exactSequenceOf(messageWithPayload(Matchers.matches(event ->
                        event instanceof PlayerBlockedEvent done
                                && done.blockerId().equals("u1") && done.blockedId().equals("u2"))),
                        Matchers.andNoMore()));
        fixture.given(new PlayerBlockedEvent("u1", "u2", AT))
                .when(BlockPlayerCommand.of("u1", "u2"))
                .expectNoEvents();
    }

    @Test
    void unblocks_once_and_blocks_again() {
        fixture.given(new PlayerBlockedEvent("u1", "u2", AT))
                .when(UnblockPlayerCommand.of("u1", "u2"))
                .expectEventsMatching(exactSequenceOf(messageWithPayload(Matchers.matches(event ->
                        event instanceof PlayerUnblockedEvent)), Matchers.andNoMore()));
        fixture.given(new PlayerBlockedEvent("u1", "u2", AT), new PlayerUnblockedEvent("u1", "u2", AT))
                .when(UnblockPlayerCommand.of("u1", "u2"))
                .expectNoEvents();
        fixture.given(new PlayerBlockedEvent("u1", "u2", AT), new PlayerUnblockedEvent("u1", "u2", AT))
                .when(BlockPlayerCommand.of("u1", "u2"))
                .expectEventsMatching(exactSequenceOf(messageWithPayload(Matchers.matches(event ->
                        event instanceof PlayerBlockedEvent)), Matchers.andNoMore()));
    }

    @Test
    void unblocks_without_prior_blocks_does_nothing() {
        fixture.givenNoPriorActivity()
                .when(UnblockPlayerCommand.of("u1", "u2"))
                .expectNoEvents();
    }

    @Test
    void refuses_self() {
        fixture.givenNoPriorActivity()
                .when(BlockPlayerCommand.of("u1", "u1"))
                .expectException(RelationProblems.CannotBlockSelfProblem.class);
    }
}
