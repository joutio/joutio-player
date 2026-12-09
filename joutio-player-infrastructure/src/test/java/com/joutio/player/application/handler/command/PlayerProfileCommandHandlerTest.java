package com.joutio.player.application.handler.command;

import com.joutio.player.domain.aggregate.PlayerProfileAggregate;
import com.joutio.player.domain.command.PlayerProfileCommand;
import com.joutio.player.domain.event.PlayerProfileEvent;
import com.joutio.player.domain.exception.PlayerProfileProblems;
import com.joutio.player.domain.identifier.PlayerIdentifier;
import com.joutio.player.domain.port.out.PseudonymClaimPort;
import org.axonframework.test.aggregate.AggregateTestFixture;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.time.Instant;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class PlayerProfileCommandHandlerTest {

    private static final Instant NOW = Instant.parse("2026-12-09T10:00:00Z");
    private static final PlayerIdentifier PLAYER = new PlayerIdentifier("player-1");
    private static final PlayerIdentifier OTHER = new PlayerIdentifier("player-2");

    private final PseudonymClaimPort claims = mock(PseudonymClaimPort.class);
    private final AggregateTestFixture<PlayerProfileAggregate> fixture =
            new AggregateTestFixture<>(PlayerProfileAggregate.class);

    @BeforeEach
    void setUp() {
        fixture.registerAnnotatedCommandHandler(new PlayerProfileCommandHandler(fixture.getRepository(), claims));
    }

    @Test
    void create_claimsTheProposedPseudonym() {
        when(claims.claim("ada", PLAYER)).thenReturn(true);

        fixture.givenNoPriorActivity()
                .when(PlayerProfileCommand.CreatePlayerProfileCommand.of(PLAYER, "Ada", NOW))
                .expectEvents(new PlayerProfileEvent.PlayerProfileCreatedEvent(PLAYER, "Ada", NOW));
    }

    @Test
    void create_withATakenPseudonym_drawsAnother() {
        when(claims.claim("ada", PLAYER)).thenReturn(false);
        when(claims.claim(anyString(), eq(PLAYER))).thenAnswer(call -> !call.getArgument(0).equals("ada"));

        fixture.givenNoPriorActivity()
                .when(PlayerProfileCommand.CreatePlayerProfileCommand.of(PLAYER, "Ada", NOW))
                .expectSuccessfulHandlerExecution()
                .expectEventsMatching(org.axonframework.test.matchers.Matchers.exactSequenceOf(
                        org.axonframework.test.matchers.Matchers.messageWithPayload(
                                org.axonframework.test.matchers.Matchers.matches(event ->
                                        event instanceof PlayerProfileEvent.PlayerProfileCreatedEvent created
                                                && !created.pseudonym().equals("Ada"))),
                        org.axonframework.test.matchers.Matchers.andNoMore()));
    }

    @Test
    void create_whenItExists_isANoOp() {
        fixture.given(new PlayerProfileEvent.PlayerProfileCreatedEvent(PLAYER, "Ada", NOW))
                .when(PlayerProfileCommand.CreatePlayerProfileCommand.of(PLAYER, "Bob", NOW))
                .expectNoEvents();
        verify(claims, never()).claim(any(), any());
    }

    @Test
    void updatePseudonym_claimsTheNewOne_andReleasesThePrevious() {
        when(claims.claim("grace", PLAYER)).thenReturn(true);

        fixture.given(new PlayerProfileEvent.PlayerProfileCreatedEvent(PLAYER, "Ada", NOW))
                .when(PlayerProfileCommand.UpdatePlayerPseudonymCommand.of(PLAYER, PLAYER, "Grace", NOW))
                .expectEvents(new PlayerProfileEvent.PlayerPseudonymUpdatedEvent(PLAYER, "Grace", "Ada", NOW));
        verify(claims).release("ada", PLAYER);
    }

    @Test
    void updatePseudonym_onlyItsCase_keepsTheClaim() {
        fixture.given(new PlayerProfileEvent.PlayerProfileCreatedEvent(PLAYER, "Ada", NOW))
                .when(PlayerProfileCommand.UpdatePlayerPseudonymCommand.of(PLAYER, PLAYER, "ADA", NOW))
                .expectEvents(new PlayerProfileEvent.PlayerPseudonymUpdatedEvent(PLAYER, "ADA", "Ada", NOW));
        verify(claims, never()).claim(any(), any());
    }

    @Test
    void updatePseudonym_taken_isRejected() {
        when(claims.claim("grace", PLAYER)).thenReturn(false);

        fixture.given(new PlayerProfileEvent.PlayerProfileCreatedEvent(PLAYER, "Ada", NOW))
                .when(PlayerProfileCommand.UpdatePlayerPseudonymCommand.of(PLAYER, PLAYER, "Grace", NOW))
                .expectException(PlayerProfileProblems.PseudonymTakenProblem.class);
    }

    @Test
    void updatePseudonym_refused_releasesTheNewClaim() {
        when(claims.claim("grace", PLAYER)).thenReturn(true);

        fixture.given(new PlayerProfileEvent.PlayerProfileCreatedEvent(PLAYER, "Ada", NOW))
                .when(PlayerProfileCommand.UpdatePlayerPseudonymCommand.of(PLAYER, OTHER, "Grace", NOW))
                .expectException(PlayerProfileProblems.ProfileNotOwnerProblem.class);
        verify(claims).release("grace", PLAYER);
        verify(claims, never()).release("ada", PLAYER);
    }

    @Test
    void updatePseudonym_invalid_isRejectedWithoutClaim() {
        fixture.given(new PlayerProfileEvent.PlayerProfileCreatedEvent(PLAYER, "Ada", NOW))
                .when(PlayerProfileCommand.UpdatePlayerPseudonymCommand.of(PLAYER, PLAYER, "1x", NOW))
                .expectException(PlayerProfileProblems.PseudonymInvalidProblem.class);
        verify(claims, never()).claim(any(), any());
    }
}
