package com.joutio.player.domain.aggregate;

import com.joutio.player.domain.command.PlayerSettingsCommand;
import com.joutio.player.domain.event.PlayerSettingsEvent;
import com.joutio.player.domain.exception.PlayerProfileProblems;
import com.joutio.player.domain.identifier.PlayerIdentifier;
import com.joutio.player.domain.identifier.PlayerSettingsIdentifier;
import com.joutio.player.domain.model.PlayerSettingsRules;
import com.joutio.player.domain.model.PlayerInterests;
import com.joutio.microservice.core.domain.model.i18n.Language;
import org.axonframework.commandhandling.CommandHandler;
import org.axonframework.eventsourcing.EventSourcingHandler;
import org.axonframework.modelling.command.AggregateIdentifier;
import org.axonframework.modelling.command.AggregateCreationPolicy;
import org.axonframework.modelling.command.AggregateLifecycle;
import org.axonframework.modelling.command.CreationPolicy;
import org.axonframework.spring.stereotype.Aggregate;
import org.jmolecules.ddd.types.AggregateRoot;

/**
 * Les réglages privés d'un joueur ({@code settings:<joueur>}) : langue, centres d'intérêt, entraînement automatique,
 * fin du parcours d'accueil. Créé au premier réglage, sur les valeurs par défaut ; un fait par réglage qui change.
 */
@Aggregate
public class PlayerSettingsAggregate implements AggregateRoot<PlayerSettingsAggregate, PlayerSettingsIdentifier> {

    @AggregateIdentifier
    private PlayerSettingsIdentifier settingsId;
    private Language language = PlayerSettingsRules.DEFAULT_LANGUAGE;
    private PlayerInterests interests = PlayerInterests.none();
    private boolean autoTrainOnTimeout = PlayerSettingsRules.DEFAULT_AUTO_TRAIN_ON_TIMEOUT;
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
        if (command.interests().equals(interests)) {
            return;
        }
        AggregateLifecycle.apply(new PlayerSettingsEvent.PlayerInterestsUpdatedEvent(
                command.playerId(),
                command.interests(),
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
}
