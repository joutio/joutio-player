package com.joutio.player.domain.aggregate;

import com.joutio.player.domain.command.PlayerSettingsCommand;
import com.joutio.player.domain.event.PlayerSettingsEvent;
import com.joutio.player.domain.exception.PlayerProfileProblems;
import com.joutio.player.domain.identifier.PlayerIdentifier;
import com.joutio.microservice.core.domain.model.i18n.Language;
import org.axonframework.test.aggregate.AggregateTestFixture;
import org.junit.jupiter.api.Test;

import java.time.Instant;
import java.util.List;

class PlayerSettingsAggregateTest {

    private static final Instant NOW = Instant.parse("2026-12-09T10:00:00Z");
    private static final PlayerIdentifier PLAYER = new PlayerIdentifier("player-1");
    private static final PlayerIdentifier OTHER = new PlayerIdentifier("player-2");

    private final AggregateTestFixture<PlayerSettingsAggregate> fixture =
            new AggregateTestFixture<>(PlayerSettingsAggregate.class);

    @Test
    void updateLanguage_fromTheDefault_recordsIt() {
        fixture.givenNoPriorActivity()
                .when(PlayerSettingsCommand.UpdatePlayerLanguageCommand.of(PLAYER, PLAYER, Language.EN, NOW))
                .expectEvents(new PlayerSettingsEvent.PlayerLanguageUpdatedEvent(PLAYER, Language.EN, NOW));
    }

    @Test
    void updateLanguage_toTheDefault_isANoOp() {
        fixture.givenNoPriorActivity()
                .when(PlayerSettingsCommand.UpdatePlayerLanguageCommand.of(PLAYER, PLAYER, Language.FR, NOW))
                .expectNoEvents();
    }

    @Test
    void updateInterests_areCanonical() {
        fixture.givenNoPriorActivity()
                .when(PlayerSettingsCommand.UpdatePlayerInterestsCommand.of(PLAYER, PLAYER,
                        List.of("science", " HISTORY "), NOW))
                .expectEvents(new PlayerSettingsEvent.PlayerInterestsUpdatedEvent(PLAYER,
                        List.of("SCIENCE", "HISTORY"), NOW));
    }

    @Test
    void updateInterests_duplicated_areRejected() {
        fixture.givenNoPriorActivity()
                .when(PlayerSettingsCommand.UpdatePlayerInterestsCommand.of(PLAYER, PLAYER,
                        List.of("SCIENCE", "science"), NOW))
                .expectException(PlayerProfileProblems.InvalidInterestsProblem.class);
    }

    @Test
    void updateInterests_tooMany_areRejected() {
        fixture.givenNoPriorActivity()
                .when(PlayerSettingsCommand.UpdatePlayerInterestsCommand.of(PLAYER, PLAYER,
                        List.of("A", "B", "C", "D"), NOW))
                .expectException(PlayerProfileProblems.InvalidInterestsProblem.class);
    }

    @Test
    void updateAutoTrain_recordsTheChange() {
        fixture.givenNoPriorActivity()
                .when(PlayerSettingsCommand.UpdatePlayerAutoTrainCommand.of(PLAYER, PLAYER, false, NOW))
                .expectEvents(new PlayerSettingsEvent.PlayerAutoTrainUpdatedEvent(PLAYER, false, NOW));
    }

    @Test
    void update_bySomeoneElse_isRejected() {
        fixture.givenNoPriorActivity()
                .when(PlayerSettingsCommand.UpdatePlayerAutoTrainCommand.of(PLAYER, OTHER, false, NOW))
                .expectException(PlayerProfileProblems.ProfileNotOwnerProblem.class);
    }

    @Test
    void completeOnboarding_happensOnce() {
        fixture.givenNoPriorActivity()
                .when(PlayerSettingsCommand.CompleteOnboardingCommand.of(PLAYER, NOW))
                .expectEvents(new PlayerSettingsEvent.PlayerOnboardingCompletedEvent(PLAYER, NOW));
        fixture.given(new PlayerSettingsEvent.PlayerOnboardingCompletedEvent(PLAYER, NOW))
                .when(PlayerSettingsCommand.CompleteOnboardingCommand.of(PLAYER, NOW))
                .expectNoEvents();
    }
}
