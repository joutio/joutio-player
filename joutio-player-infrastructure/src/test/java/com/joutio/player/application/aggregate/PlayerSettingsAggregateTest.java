package com.joutio.player.application.aggregate;

import com.joutio.microservice.core.domain.model.i18n.Language;
import com.joutio.player.domain.command.PlayerSettingsCommand;
import com.joutio.player.domain.event.PlayerSettingsEvent;
import com.joutio.player.domain.exception.PlayerProfileProblems;
import com.joutio.player.domain.identifier.PlayerIdentifier;
import org.axonframework.test.aggregate.AggregateTestFixture;
import org.junit.jupiter.api.Test;

import java.time.Instant;

class PlayerSettingsAggregateTest {

    private static final Instant NOW = Instant.parse("2026-12-09T10:00:00Z");
    private static final PlayerIdentifier PLAYER = new PlayerIdentifier("player-1");
    private static final PlayerIdentifier OTHER = new PlayerIdentifier("player-2");

    private final AggregateTestFixture<PlayerSettingsAggregate> fixture =
            new AggregateTestFixture<>(PlayerSettingsAggregate.class);

    @Test
    void updateLanguage_fromTheDefault_recordsIt() {
        fixture.givenCurrentTime(NOW)
                .when(PlayerSettingsCommand.UpdatePlayerLanguageCommand.of(PLAYER, PLAYER, Language.EN))
                .expectEvents(new PlayerSettingsEvent.PlayerLanguageUpdatedEvent(PLAYER, Language.EN, NOW));
    }

    @Test
    void updateLanguage_toTheDefault_isANoOp() {
        fixture.givenCurrentTime(NOW)
                .when(PlayerSettingsCommand.UpdatePlayerLanguageCommand.of(PLAYER, PLAYER, Language.FR))
                .expectNoEvents();
    }

    @Test
    void updateAutoTrain_recordsTheChange() {
        fixture.givenCurrentTime(NOW)
                .when(PlayerSettingsCommand.UpdatePlayerAutoTrainCommand.of(PLAYER, PLAYER, false))
                .expectEvents(new PlayerSettingsEvent.PlayerAutoTrainUpdatedEvent(PLAYER, false, NOW));
    }

    @Test
    void update_bySomeoneElse_isRejected() {
        fixture.givenCurrentTime(NOW)
                .when(PlayerSettingsCommand.UpdatePlayerAutoTrainCommand.of(PLAYER, OTHER, false))
                .expectException(PlayerProfileProblems.ProfileNotOwnerProblem.class);
    }
}
