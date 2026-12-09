package com.joutio.player.domain.aggregate;

import com.joutio.player.domain.command.PlayerProfileCommand;
import com.joutio.player.domain.event.PlayerProfileEvent;
import com.joutio.player.domain.exception.PlayerProfileProblems;
import com.joutio.player.domain.identifier.PlayerIdentifier;
import com.joutio.player.domain.identifier.TopicIdentifier;
import com.joutio.player.domain.model.EquippedTitle;
import org.axonframework.test.aggregate.AggregateTestFixture;
import org.junit.jupiter.api.Test;

import java.time.Instant;

/** Les champs du profil hors pseudonyme ; la création et le pseudonyme sont testés avec leur handler applicatif. */
class PlayerProfileAggregateTest {

    private static final Instant NOW = Instant.parse("2026-12-09T10:00:00Z");
    private static final PlayerIdentifier PLAYER = new PlayerIdentifier("player-1");
    private static final PlayerIdentifier OTHER = new PlayerIdentifier("player-2");

    private final AggregateTestFixture<PlayerProfileAggregate> fixture =
            new AggregateTestFixture<>(PlayerProfileAggregate.class);

    @Test
    void updateAvatar_recordsTheNewAvatar() {
        fixture.given(created())
                .when(PlayerProfileCommand.UpdatePlayerAvatarCommand.of(PLAYER, PLAYER, "{\"seed\":1}", NOW))
                .expectEvents(new PlayerProfileEvent.PlayerAvatarUpdatedEvent(PLAYER, "{\"seed\":1}", NOW));
    }

    @Test
    void updateAvatar_unchanged_isANoOp() {
        fixture.given(created(), new PlayerProfileEvent.PlayerAvatarUpdatedEvent(PLAYER, "a", NOW))
                .when(PlayerProfileCommand.UpdatePlayerAvatarCommand.of(PLAYER, PLAYER, "a", NOW))
                .expectNoEvents();
    }

    @Test
    void updateBio_blank_clearsTheBio() {
        fixture.given(created(), new PlayerProfileEvent.PlayerBioUpdatedEvent(PLAYER, "Hello", NOW))
                .when(PlayerProfileCommand.UpdatePlayerBioCommand.of(PLAYER, PLAYER, " ", NOW))
                .expectEvents(new PlayerProfileEvent.PlayerBioUpdatedEvent(PLAYER, null, NOW));
    }

    @Test
    void updateBio_tooLong_isRejected() {
        fixture.given(created())
                .when(PlayerProfileCommand.UpdatePlayerBioCommand.of(PLAYER, PLAYER, "x".repeat(301), NOW))
                .expectException(PlayerProfileProblems.BioTooLongProblem.class);
    }

    @Test
    void updateCountry_isUpperCased() {
        fixture.given(created())
                .when(PlayerProfileCommand.UpdatePlayerCountryCommand.of(PLAYER, PLAYER, "fr", NOW))
                .expectEvents(new PlayerProfileEvent.PlayerCountryUpdatedEvent(PLAYER, "FR", NOW));
    }

    @Test
    void updateCountry_unknown_isRejected() {
        fixture.given(created())
                .when(PlayerProfileCommand.UpdatePlayerCountryCommand.of(PLAYER, PLAYER, "ZZ", NOW))
                .expectException(PlayerProfileProblems.InvalidCountryProblem.class);
    }

    @Test
    void updateBanner_recordsTheBanner() {
        fixture.given(created())
                .when(PlayerProfileCommand.UpdatePlayerBannerCommand.of(PLAYER, PLAYER, "https://img/b.png", NOW))
                .expectEvents(new PlayerProfileEvent.PlayerBannerUpdatedEvent(PLAYER, "https://img/b.png", NOW));
    }

    @Test
    void updateEquippedTitle_recordsTheTitle() {
        EquippedTitle title = new EquippedTitle(new TopicIdentifier("topic-1"), "OR");
        fixture.given(created())
                .when(PlayerProfileCommand.UpdatePlayerEquippedTitleCommand.of(PLAYER, PLAYER, title, NOW))
                .expectEvents(new PlayerProfileEvent.PlayerEquippedTitleUpdatedEvent(PLAYER, title, NOW));
    }

    @Test
    void updateEquippedTitle_malformedTier_isRejected() {
        EquippedTitle title = new EquippedTitle(new TopicIdentifier("topic-1"), "gold");
        fixture.given(created())
                .when(PlayerProfileCommand.UpdatePlayerEquippedTitleCommand.of(PLAYER, PLAYER, title, NOW))
                .expectException(PlayerProfileProblems.EquippedTitleInvalidProblem.class);
    }

    @Test
    void update_bySomeoneElse_isRejected() {
        fixture.given(created())
                .when(PlayerProfileCommand.UpdatePlayerBioCommand.of(PLAYER, OTHER, "Hello", NOW))
                .expectException(PlayerProfileProblems.ProfileNotOwnerProblem.class);
    }

    private static PlayerProfileEvent.PlayerProfileCreatedEvent created() {
        return new PlayerProfileEvent.PlayerProfileCreatedEvent(PLAYER, "Player_one", NOW);
    }
}
