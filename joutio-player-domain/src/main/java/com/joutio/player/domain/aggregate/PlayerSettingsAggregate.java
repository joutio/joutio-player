package com.joutio.player.domain.aggregate;

import com.joutio.player.domain.command.PlayerSettingsCommand;
import com.joutio.player.domain.event.PlayerSettingsEvent;
import com.joutio.player.domain.exception.ProfileProblems;
import com.joutio.player.domain.model.PlayerSettings;
import com.joutio.player.domain.model.PlayerSettingsPatch;
import com.joutio.player.domain.model.ProfileRules;
import org.axonframework.commandhandling.CommandHandler;
import org.axonframework.eventsourcing.EventSourcingHandler;
import org.axonframework.modelling.command.AggregateCreationPolicy;
import org.axonframework.modelling.command.AggregateIdentifier;
import org.axonframework.modelling.command.AggregateLifecycle;
import org.axonframework.modelling.command.CreationPolicy;
import org.axonframework.spring.stereotype.Aggregate;

import java.time.Instant;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;

/**
 * Les réglages privés d'un joueur ({@code settings:<userId>}) : langue, centres d'intérêt, entraînement automatique,
 * fin du parcours d'accueil. Créé au premier réglage (valeurs par défaut avant) ; chaque changement émet les réglages
 * entiers.
 */
@Aggregate
public class PlayerSettingsAggregate {

    @AggregateIdentifier
    private String settingsId;
    private PlayerSettings settings = PlayerSettings.defaults();

    protected PlayerSettingsAggregate() {
    }

    @CommandHandler
    @CreationPolicy(AggregateCreationPolicy.CREATE_IF_MISSING)
    public void handle(PlayerSettingsCommand.EditPlayerSettingsCommand command) {
        if (!command.userId().equals(command.requestedBy())) {
            throw new ProfileProblems.ProfileNotOwnerProblem(command.userId(), command.requestedBy());
        }
        PlayerSettingsPatch patch = command.patch();
        PlayerSettings next = new PlayerSettings(
                patch.language() == null ? settings.language() : patch.language(),
                patch.interests() == null ? settings.interests() : validInterests(command.userId(), patch.interests()),
                patch.autoTrainOnTimeout() == null ? settings.autoTrainOnTimeout() : patch.autoTrainOnTimeout(),
                settings.onboardingCompletedAt());
        change(command.userId(), next);
    }

    @CommandHandler
    @CreationPolicy(AggregateCreationPolicy.CREATE_IF_MISSING)
    public void handle(PlayerSettingsCommand.CompleteOnboardingCommand command) {
        if (settings.onboardingCompletedAt() != null) {
            return;
        }
        change(command.userId(), new PlayerSettings(settings.language(), settings.interests(),
                settings.autoTrainOnTimeout(), command.completedAt()));
    }

    @EventSourcingHandler
    void on(PlayerSettingsEvent.PlayerSettingsChangedEvent event) {
        this.settingsId = PlayerSettingsCommand.settingsId(event.userId());
        this.settings = event.settings();
    }

    private void change(String userId, PlayerSettings next) {
        if (!next.equals(settings)) {
            AggregateLifecycle.apply(new PlayerSettingsEvent.PlayerSettingsChangedEvent(userId, next, Instant.now()));
        }
    }

    /**
     * Codes canoniques en majuscules, sans doublon, {@link ProfileRules#MAX_INTERESTS} au plus. L'appartenance à
     * {@code TopicCategory} est vérifiée par le BFF : player ne dépend pas de theme.
     */
    private static List<String> validInterests(String userId, List<String> interests) {
        if (interests.size() > ProfileRules.MAX_INTERESTS) {
            throw new ProfileProblems.InvalidInterestsProblem(userId,
                    "At most " + ProfileRules.MAX_INTERESTS + " interests are allowed");
        }
        LinkedHashSet<String> unique = new LinkedHashSet<>();
        for (String raw : interests) {
            String code = raw == null ? "" : raw.trim().toUpperCase(Locale.ROOT);
            if (code.isEmpty() || code.length() > ProfileRules.MAX_INTEREST_CODE_LENGTH
                    || !ProfileRules.INTEREST_CODE_PATTERN.matcher(code).matches()) {
                throw new ProfileProblems.InvalidInterestsProblem(userId,
                        "Interest code must be an uppercase category code");
            }
            if (!unique.add(code)) {
                throw new ProfileProblems.InvalidInterestsProblem(userId, "Interest codes must be unique");
            }
        }
        return List.copyOf(unique);
    }
}
