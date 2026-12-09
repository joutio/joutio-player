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
import org.axonframework.test.aggregate.AggregateTestFixture;
import org.junit.jupiter.api.Test;

import java.time.Instant;

/** Les champs du profil hors pseudonyme ; la création et le pseudonyme sont testés avec leur handler applicatif. */
class PlayerProfileAggregateTest {

    private static final Instant NOW = Instant.parse("2026-12-09T10:00:00Z");
    private static final PlayerIdentifier PLAYER = new PlayerIdentifier("player-1");
    private static final PlayerIdentifier OTHER = new PlayerIdentifier("player-2");
    private static final AvatarOptions AVATAR = new AvatarOptions("{\"seed\":1}");
    private static final PlayerBio BIO = new PlayerBio("Hello");

    private final AggregateTestFixture<PlayerProfileAggregate> fixture =
            new AggregateTestFixture<>(PlayerProfileAggregate.class);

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
        return new PlayerProfileEvent.PlayerProfileCreatedEvent(PLAYER, new Pseudonym("Player_one"), NOW);
    }
}
