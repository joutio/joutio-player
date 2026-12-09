package com.joutio.player.domain.aggregate;

import com.joutio.player.domain.command.PlayerProfileCommand;
import com.joutio.player.domain.event.PlayerProfileEvent;
import com.joutio.player.domain.exception.PlayerProfileProblems;
import com.joutio.player.domain.identifier.PlayerIdentifier;
import com.joutio.player.domain.identifier.TopicIdentifier;
import com.joutio.player.domain.model.AvatarOptions;
import com.joutio.player.domain.model.BannerUrl;
import com.joutio.player.domain.model.CountryCode;
import com.joutio.player.domain.model.EquippedTitle;
import com.joutio.player.domain.model.PlayerBio;
import com.joutio.player.domain.model.Pseudonym;
import com.joutio.player.domain.model.TitleTier;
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

class PlayerProfileAggregateTest {

    private static final Instant NOW = Instant.parse("2026-12-09T10:00:00Z");
    private static final PlayerIdentifier PLAYER = new PlayerIdentifier("player-1");
    private static final PlayerIdentifier OTHER = new PlayerIdentifier("player-2");
    private static final AvatarOptions AVATAR = new AvatarOptions("{\"seed\":1}");
    private static final PlayerBio BIO = new PlayerBio("Hello");
    private static final Pseudonym ADA = new Pseudonym("Ada");
    private static final Pseudonym GRACE = new Pseudonym("Grace");

    private final PseudonymClaimPort claims = mock(PseudonymClaimPort.class);
    private final AggregateTestFixture<PlayerProfileAggregate> fixture =
            new AggregateTestFixture<>(PlayerProfileAggregate.class);

    @BeforeEach
    void setUp() {
        fixture.registerInjectableResource(claims);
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
        fixture.given(createdAs(ADA))
                .when(PlayerProfileCommand.CreatePlayerProfileCommand.of(PLAYER, GRACE, NOW))
                .expectNoEvents();
        verify(claims, never()).claim(any(), any());
    }

    @Test
    void updatePseudonym_claimsTheNewOne_andReleasesThePrevious() {
        when(claims.claim(GRACE, PLAYER)).thenReturn(true);

        fixture.given(createdAs(ADA))
                .when(PlayerProfileCommand.UpdatePlayerPseudonymCommand.of(PLAYER, PLAYER, GRACE, NOW))
                .expectEvents(new PlayerProfileEvent.PlayerPseudonymUpdatedEvent(PLAYER, GRACE, ADA, NOW));
        verify(claims).release(ADA, PLAYER);
    }

    @Test
    void updatePseudonym_onlyItsCase_keepsTheClaim() {
        Pseudonym upperCase = new Pseudonym("ADA");

        fixture.given(createdAs(ADA))
                .when(PlayerProfileCommand.UpdatePlayerPseudonymCommand.of(PLAYER, PLAYER, upperCase, NOW))
                .expectEvents(new PlayerProfileEvent.PlayerPseudonymUpdatedEvent(PLAYER, upperCase, ADA, NOW));
        verify(claims, never()).claim(any(), any());
    }

    @Test
    void updatePseudonym_taken_isRejected() {
        when(claims.claim(GRACE, PLAYER)).thenReturn(false);

        fixture.given(createdAs(ADA))
                .when(PlayerProfileCommand.UpdatePlayerPseudonymCommand.of(PLAYER, PLAYER, GRACE, NOW))
                .expectException(PlayerProfileProblems.PseudonymTakenProblem.class);
        verify(claims, never()).release(any(), any());
    }

    @Test
    void updatePseudonym_bySomeoneElse_isRejectedWithoutClaim() {
        fixture.given(createdAs(ADA))
                .when(PlayerProfileCommand.UpdatePlayerPseudonymCommand.of(PLAYER, OTHER, GRACE, NOW))
                .expectException(PlayerProfileProblems.ProfileNotOwnerProblem.class);
        verify(claims, never()).claim(any(), any());
    }

    @Test
    void updateAvatar_recordsTheNewAvatar() {
        fixture.given(created())
                .when(PlayerProfileCommand.UpdatePlayerAvatarCommand.of(PLAYER, PLAYER, AVATAR, NOW))
                .expectEvents(new PlayerProfileEvent.PlayerAvatarUpdatedEvent(PLAYER, AVATAR, NOW));
    }

    @Test
    void updateAvatar_unchanged_isANoOp() {
        fixture.given(created(), new PlayerProfileEvent.PlayerAvatarUpdatedEvent(PLAYER, AVATAR, NOW))
                .when(PlayerProfileCommand.UpdatePlayerAvatarCommand.of(PLAYER, PLAYER, AVATAR, NOW))
                .expectNoEvents();
    }

    @Test
    void updateBio_null_clearsTheBio() {
        fixture.given(created(), new PlayerProfileEvent.PlayerBioUpdatedEvent(PLAYER, BIO, NOW))
                .when(PlayerProfileCommand.UpdatePlayerBioCommand.of(PLAYER, PLAYER, null, NOW))
                .expectEvents(new PlayerProfileEvent.PlayerBioUpdatedEvent(PLAYER, null, NOW));
    }

    @Test
    void updateBio_null_withoutBio_isANoOp() {
        fixture.given(created())
                .when(PlayerProfileCommand.UpdatePlayerBioCommand.of(PLAYER, PLAYER, null, NOW))
                .expectNoEvents();
    }

    @Test
    void updateCountry_recordsTheCountry() {
        CountryCode france = new CountryCode("fr");
        fixture.given(created())
                .when(PlayerProfileCommand.UpdatePlayerCountryCommand.of(PLAYER, PLAYER, france, NOW))
                .expectEvents(new PlayerProfileEvent.PlayerCountryUpdatedEvent(PLAYER, france, NOW));
    }

    @Test
    void updateBanner_recordsTheBanner() {
        BannerUrl banner = new BannerUrl("https://img/b.png");
        fixture.given(created())
                .when(PlayerProfileCommand.UpdatePlayerBannerCommand.of(PLAYER, PLAYER, banner, NOW))
                .expectEvents(new PlayerProfileEvent.PlayerBannerUpdatedEvent(PLAYER, banner, NOW));
    }

    @Test
    void updateEquippedTitle_recordsTheTitle() {
        EquippedTitle title = new EquippedTitle(new TopicIdentifier("topic-1"), new TitleTier("OR"));
        fixture.given(created())
                .when(PlayerProfileCommand.UpdatePlayerEquippedTitleCommand.of(PLAYER, PLAYER, title, NOW))
                .expectEvents(new PlayerProfileEvent.PlayerEquippedTitleUpdatedEvent(PLAYER, title, NOW));
    }

    @Test
    void update_bySomeoneElse_isRejected() {
        fixture.given(created())
                .when(PlayerProfileCommand.UpdatePlayerBioCommand.of(PLAYER, OTHER, BIO, NOW))
                .expectException(PlayerProfileProblems.ProfileNotOwnerProblem.class);
    }

    private static PlayerProfileEvent.PlayerProfileCreatedEvent created() {
        return createdAs(new Pseudonym("Player_one"));
    }

    private static PlayerProfileEvent.PlayerProfileCreatedEvent createdAs(Pseudonym pseudonym) {
        return new PlayerProfileEvent.PlayerProfileCreatedEvent(PLAYER, pseudonym, NOW);
    }
}
