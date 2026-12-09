package com.joutio.player.application.handler.command;

import com.joutio.player.domain.aggregate.PlayerProfileAggregate;
import com.joutio.player.domain.command.PlayerProfileCommand;
import com.joutio.player.domain.event.PlayerProfileEvent;
import com.joutio.player.domain.exception.PlayerProfileProblems;
import com.joutio.player.domain.identifier.PlayerIdentifier;
import com.joutio.player.domain.model.Pseudonym;
import com.joutio.player.domain.port.out.PseudonymClaimPort;
import org.axonframework.test.aggregate.AggregateTestFixture;
import org.axonframework.test.matchers.Matchers;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.time.Instant;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class PlayerProfileCommandHandlerTest {

    private static final Instant NOW = Instant.parse("2026-12-09T10:00:00Z");
    private static final PlayerIdentifier PLAYER = new PlayerIdentifier("player-1");
    private static final PlayerIdentifier OTHER = new PlayerIdentifier("player-2");
    private static final Pseudonym ADA = new Pseudonym("Ada");
    private static final Pseudonym GRACE = new Pseudonym("Grace");

    private final PseudonymClaimPort claims = mock(PseudonymClaimPort.class);
    private final AggregateTestFixture<PlayerProfileAggregate> fixture =
            new AggregateTestFixture<>(PlayerProfileAggregate.class);

    @BeforeEach
    void setUp() {
        fixture.registerAnnotatedCommandHandler(new PlayerProfileCommandHandler(fixture.getRepository(), claims));
    }

    @Test
    void create_claimsTheProposedPseudonym() {
        when(claims.claim(ADA, PLAYER)).thenReturn(true);

        fixture.givenNoPriorActivity()
                .when(PlayerProfileCommand.CreatePlayerProfileCommand.of(PLAYER, ADA, NOW))
                .expectEvents(new PlayerProfileEvent.PlayerProfileCreatedEvent(PLAYER, ADA, NOW));
    }

    @Test
    void create_withATakenPseudonym_drawsAnother() {
        when(claims.claim(any(), eq(PLAYER))).thenAnswer(call -> !call.getArgument(0).equals(ADA));

        fixture.givenNoPriorActivity()
                .when(PlayerProfileCommand.CreatePlayerProfileCommand.of(PLAYER, ADA, NOW))
                .expectSuccessfulHandlerExecution()
                .expectEventsMatching(Matchers.exactSequenceOf(
                        Matchers.messageWithPayload(Matchers.matches(event ->
                                event instanceof PlayerProfileEvent.PlayerProfileCreatedEvent created
                                        && !created.pseudonym().equals(ADA))),
                        Matchers.andNoMore()));
    }

    @Test
    void create_whenItExists_isANoOp() {
        fixture.given(new PlayerProfileEvent.PlayerProfileCreatedEvent(PLAYER, ADA, NOW))
                .when(PlayerProfileCommand.CreatePlayerProfileCommand.of(PLAYER, GRACE, NOW))
                .expectNoEvents();
        verify(claims, never()).claim(any(), any());
    }

    @Test
    void updatePseudonym_claimsTheNewOne_andReleasesThePrevious() {
        when(claims.claim(GRACE, PLAYER)).thenReturn(true);

        fixture.given(new PlayerProfileEvent.PlayerProfileCreatedEvent(PLAYER, ADA, NOW))
                .when(PlayerProfileCommand.UpdatePlayerPseudonymCommand.of(PLAYER, PLAYER, GRACE, NOW))
                .expectEvents(new PlayerProfileEvent.PlayerPseudonymUpdatedEvent(PLAYER, GRACE, ADA, NOW));
        verify(claims).release(ADA, PLAYER);
    }

    @Test
    void updatePseudonym_onlyItsCase_keepsTheClaim() {
        Pseudonym upperCase = new Pseudonym("ADA");

        fixture.given(new PlayerProfileEvent.PlayerProfileCreatedEvent(PLAYER, ADA, NOW))
                .when(PlayerProfileCommand.UpdatePlayerPseudonymCommand.of(PLAYER, PLAYER, upperCase, NOW))
                .expectEvents(new PlayerProfileEvent.PlayerPseudonymUpdatedEvent(PLAYER, upperCase, ADA, NOW));
        verify(claims, never()).claim(any(), any());
    }

    @Test
    void updatePseudonym_taken_isRejected() {
        when(claims.claim(GRACE, PLAYER)).thenReturn(false);

        fixture.given(new PlayerProfileEvent.PlayerProfileCreatedEvent(PLAYER, ADA, NOW))
                .when(PlayerProfileCommand.UpdatePlayerPseudonymCommand.of(PLAYER, PLAYER, GRACE, NOW))
                .expectException(PlayerProfileProblems.PseudonymTakenProblem.class);
    }

    @Test
    void updatePseudonym_refused_releasesTheNewClaim() {
        when(claims.claim(GRACE, PLAYER)).thenReturn(true);

        fixture.given(new PlayerProfileEvent.PlayerProfileCreatedEvent(PLAYER, ADA, NOW))
                .when(PlayerProfileCommand.UpdatePlayerPseudonymCommand.of(PLAYER, OTHER, GRACE, NOW))
                .expectException(PlayerProfileProblems.ProfileNotOwnerProblem.class);
        verify(claims).release(GRACE, PLAYER);
        verify(claims, never()).release(ADA, PLAYER);
    }
}
