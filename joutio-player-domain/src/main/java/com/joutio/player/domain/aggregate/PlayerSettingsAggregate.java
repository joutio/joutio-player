package com.joutio.player.domain.aggregate;

import com.joutio.player.domain.command.PlayerSettingsCommand;
import com.joutio.player.domain.event.PlayerSettingsEvent;
import com.joutio.player.domain.exception.PlayerProfileProblems;
import com.joutio.player.domain.identifier.PlayerIdentifier;
import com.joutio.player.domain.identifier.PlayerSettingsIdentifier;
import com.joutio.player.domain.model.ProfileRules;
import com.joutio.microservice.core.domain.model.i18n.Language;
import org.axonframework.commandhandling.CommandHandler;
import org.axonframework.eventsourcing.EventSourcingHandler;
import org.axonframework.modelling.command.AggregateIdentifier;
import org.axonframework.modelling.command.AggregateCreationPolicy;
import org.axonframework.modelling.command.AggregateLifecycle;
import org.axonframework.modelling.command.CreationPolicy;
import org.axonframework.spring.stereotype.Aggregate;
import org.jmolecules.ddd.types.AggregateRoot;

import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;

/**
 * Les réglages privés d'un joueur ({@code settings:<joueur>}) : langue, centres d'intérêt, entraînement automatique,
 * fin du parcours d'accueil. Créé au premier réglage, sur les valeurs par défaut ; un fait par réglage qui change.
 */
@Aggregate
public class PlayerSettingsAggregate implements AggregateRoot<PlayerSettingsAggregate, PlayerSettingsIdentifier> {

    @AggregateIdentifier
    private PlayerSettingsIdentifier settingsId;
    private Language language = ProfileRules.DEFAULT_LANGUAGE;
    private List<String> interests = List.of();
    private boolean autoTrainOnTimeout = ProfileRules.DEFAULT_AUTO_TRAIN_ON_TIMEOUT;
    private boolean onboardingCompleted;

    protected PlayerSettingsAggregate() {
    }

    @Override
    public PlayerSettingsIdentifier getId() {
        return settingsId;
    }

    @CommandHandler
    @CreationPolicy(AggregateCreationPolicy.CREATE_IF_MISSING)
    public void handle(PlayerSettingsCommand.UpdatePlayerLanguageCommand command) {
        requireOwner(command.playerId(), command.requestedBy());
        if (command.language() == language) {
            return;
        }
        AggregateLifecycle.apply(new PlayerSettingsEvent.PlayerLanguageUpdatedEvent(
                command.playerId(),
                command.language(),
                command.updatedAt()));
    }

    @CommandHandler
    @CreationPolicy(AggregateCreationPolicy.CREATE_IF_MISSING)
    public void handle(PlayerSettingsCommand.UpdatePlayerInterestsCommand command) {
        requireOwner(command.playerId(), command.requestedBy());
        List<String> nextInterests = validInterests(command.playerId(), command.interests());
        if (nextInterests.equals(interests)) {
            return;
        }
        AggregateLifecycle.apply(new PlayerSettingsEvent.PlayerInterestsUpdatedEvent(
                command.playerId(),
                nextInterests,
                command.updatedAt()));
    }

    @CommandHandler
    @CreationPolicy(AggregateCreationPolicy.CREATE_IF_MISSING)
    public void handle(PlayerSettingsCommand.UpdatePlayerAutoTrainCommand command) {
        requireOwner(command.playerId(), command.requestedBy());
        if (command.autoTrainOnTimeout() == autoTrainOnTimeout) {
            return;
        }
        AggregateLifecycle.apply(new PlayerSettingsEvent.PlayerAutoTrainUpdatedEvent(
                command.playerId(),
                command.autoTrainOnTimeout(),
                command.updatedAt()));
    }

    /** Idempotente : le parcours d'accueil ne s'achève qu'une fois. */
    @CommandHandler
    @CreationPolicy(AggregateCreationPolicy.CREATE_IF_MISSING)
    public void handle(PlayerSettingsCommand.CompleteOnboardingCommand command) {
        if (onboardingCompleted) {
            return;
        }
        AggregateLifecycle.apply(new PlayerSettingsEvent.PlayerOnboardingCompletedEvent(
                command.playerId(),
                command.completedAt()));
    }

    @EventSourcingHandler
    void on(PlayerSettingsEvent.PlayerLanguageUpdatedEvent event) {
        identify(event);
        this.language = event.language();
    }

    @EventSourcingHandler
    void on(PlayerSettingsEvent.PlayerInterestsUpdatedEvent event) {
        identify(event);
        this.interests = event.interests();
    }

    @EventSourcingHandler
    void on(PlayerSettingsEvent.PlayerAutoTrainUpdatedEvent event) {
        identify(event);
        this.autoTrainOnTimeout = event.autoTrainOnTimeout();
    }

    @EventSourcingHandler
    void on(PlayerSettingsEvent.PlayerOnboardingCompletedEvent event) {
        identify(event);
        this.onboardingCompleted = true;
    }

    private static void requireOwner(PlayerIdentifier playerId, PlayerIdentifier requestedBy) {
        if (!playerId.equals(requestedBy)) {
            throw new PlayerProfileProblems.ProfileNotOwnerProblem(playerId, requestedBy);
        }
    }

    /** N'importe quel fait peut être le premier : chacun pose l'identifiant. */
    private void identify(PlayerSettingsEvent event) {
        this.settingsId = PlayerSettingsIdentifier.of(event.playerId());
    }

    /**
     * Codes canoniques en majuscules, sans doublon, {@link ProfileRules#MAX_INTERESTS} au plus. L'appartenance à
     * {@code TopicCategory} est vérifiée par le BFF : player ne dépend pas de theme.
     */
    private static List<String> validInterests(PlayerIdentifier playerId, List<String> candidates) {
        if (candidates.size() > ProfileRules.MAX_INTERESTS) {
            throw new PlayerProfileProblems.InvalidInterestsProblem(
                    playerId,
                    "At most " + ProfileRules.MAX_INTERESTS + " interests are allowed");
        }
        LinkedHashSet<String> unique = new LinkedHashSet<>();
        for (String raw : candidates) {
            String code = canonicalInterest(raw);
            if (!isValidInterest(code)) {
                throw new PlayerProfileProblems.InvalidInterestsProblem(
                        playerId,
                        "Interest code must be an uppercase category code");
            }
            if (!unique.add(code)) {
                throw new PlayerProfileProblems.InvalidInterestsProblem(playerId, "Interest codes must be unique");
            }
        }
        return List.copyOf(unique);
    }

    private static String canonicalInterest(String raw) {
        if (raw == null) {
            return "";
        }
        return raw.trim().toUpperCase(Locale.ROOT);
    }

    private static boolean isValidInterest(String code) {
        return !code.isEmpty()
                && code.length() <= ProfileRules.MAX_INTEREST_CODE_LENGTH
                && ProfileRules.INTEREST_CODE_PATTERN.matcher(code).matches();
    }
}
