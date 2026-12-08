package com.joutio.player.domain.aggregate;

import com.joutio.microservice.core.domain.model.i18n.Language;
import com.joutio.player.domain.command.PlayerSettingsCommand.CompleteOnboardingCommand;
import com.joutio.player.domain.command.PlayerSettingsCommand.EditPlayerSettingsCommand;
import com.joutio.player.domain.event.PlayerSettingsEvent.PlayerSettingsChangedEvent;
import com.joutio.player.domain.exception.ProfileProblems;
import com.joutio.player.domain.model.PlayerSettings;
import com.joutio.player.domain.model.PlayerSettingsPatch;
import org.axonframework.test.aggregate.AggregateTestFixture;
import org.junit.jupiter.api.Test;

import java.time.Instant;
import java.util.List;

import static com.joutio.player.domain.aggregate.PlayerProfileAggregateTest.only;

class PlayerSettingsAggregateTest {

    private static final Instant NOW = Instant.parse("2026-09-20T10:00:00Z");

    private final AggregateTestFixture<PlayerSettingsAggregate> fixture =
            new AggregateTestFixture<>(PlayerSettingsAggregate.class);

    @Test
    void firstSetting_startsFromTheDefaults() {
        fixture.givenNoPriorActivity()
                .when(edit(PlayerSettingsPatch.language(Language.EN)))
                .expectEventsMatching(only(PlayerSettingsChangedEvent.class, event -> event.settings().equals(
                        new PlayerSettings("user-1", Language.EN, List.of(), true, null, 0))));
    }

    @Test
    void defaultValues_emitNothing() {
        fixture.givenNoPriorActivity().when(edit(PlayerSettingsPatch.language(Language.FR))).expectNoEvents();
        fixture.givenNoPriorActivity().when(edit(PlayerSettingsPatch.autoTrainOnTimeout(true))).expectNoEvents();
        fixture.givenNoPriorActivity().when(edit(PlayerSettingsPatch.interests(List.of()))).expectNoEvents();
    }

    @Test
    void interests_areNormalizedAndOrdered() {
        fixture.givenNoPriorActivity()
                .when(edit(PlayerSettingsPatch.interests(List.of(" history", "SCIENCE"))))
                .expectEventsMatching(only(PlayerSettingsChangedEvent.class,
                        event -> event.settings().interests().equals(List.of("HISTORY", "SCIENCE"))));
    }

    @Test
    void invalidInterests_areRejected() {
        for (List<String> invalid : List.of(List.of("A", "B", "C", "D"), List.of("HISTORY", "history"),
                List.of("not-a-code"))) {
            fixture.givenNoPriorActivity()
                    .when(edit(PlayerSettingsPatch.interests(invalid)))
                    .expectException(ProfileProblems.InvalidInterestsProblem.class);
        }
    }

    @Test
    void editByAnotherPlayer_isRejected() {
        fixture.givenNoPriorActivity()
                .when(EditPlayerSettingsCommand.of("user-1", "user-2", PlayerSettingsPatch.language(Language.EN)))
                .expectException(ProfileProblems.ProfileNotOwnerProblem.class);
    }

    @Test
    void onboarding_completesOnce_andKeepsTheOtherSettings() {
        PlayerSettings english = new PlayerSettings("user-1", Language.EN, List.of("HISTORY"), false, null, 0);
        fixture.given(new PlayerSettingsChangedEvent("user-1", english, NOW))
                .when(CompleteOnboardingCommand.of("user-1", NOW))
                .expectEventsMatching(only(PlayerSettingsChangedEvent.class, event -> event.settings().equals(
                        new PlayerSettings("user-1", Language.EN, List.of("HISTORY"), false, NOW, 1))));
        fixture.given(new PlayerSettingsChangedEvent("user-1", new PlayerSettings("user-1", Language.EN, List.of(), true, NOW, 0),
                        NOW))
                .when(CompleteOnboardingCommand.of("user-1", NOW.plusSeconds(60)))
                .expectNoEvents();
    }

    private static EditPlayerSettingsCommand edit(PlayerSettingsPatch patch) {
        return EditPlayerSettingsCommand.of("user-1", "user-1", patch);
    }
}
