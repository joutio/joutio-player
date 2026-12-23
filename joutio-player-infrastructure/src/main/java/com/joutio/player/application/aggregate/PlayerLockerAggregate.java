package com.joutio.player.application.aggregate;

import com.joutio.player.domain.command.PlayerLockerCommand;
import com.joutio.player.domain.event.PlayerLockerEvent;
import com.joutio.player.domain.identifier.PlayerLockerIdentifier;
import com.joutio.player.domain.model.EquippedTitle;
import com.joutio.player.domain.model.LockerStyles;
import com.joutio.player.domain.model.PlayerAvatar;
import com.joutio.player.domain.model.ReachedTitles;
import org.axonframework.commandhandling.CommandHandler;
import org.axonframework.eventhandling.GenericEventMessage;
import org.axonframework.eventsourcing.EventSourcingHandler;
import org.axonframework.modelling.command.AggregateCreationPolicy;
import org.axonframework.modelling.command.AggregateIdentifier;
import org.axonframework.modelling.command.AggregateLifecycle;
import org.axonframework.modelling.command.CreationPolicy;
import org.axonframework.spring.stereotype.Aggregate;
import org.jmolecules.ddd.types.AggregateRoot;
import org.jspecify.annotations.Nullable;

import java.time.Instant;

/**
 * Le casier d'un joueur ({@code locker:<joueur>}) : ce qu'il possède (styles d'avatar, titres atteints) et ce qu'il
 * porte, seul juge de l'invariant « ce qui est porté appartient au casier ». Le joueur porte et ôte ; ce qu'il possède
 * arrive des autres contextes, traduit en commandes du casier par {@code LockerTranslationHandler}. Créé au premier
 * fait. Un style perdu (fin du Premium) reste porté, mais ne se choisit plus.
 */
@Aggregate
public class PlayerLockerAggregate implements AggregateRoot<PlayerLockerAggregate, PlayerLockerIdentifier> {

    @AggregateIdentifier
    private PlayerLockerIdentifier lockerId;
    private LockerStyles styles = LockerStyles.none();
    private ReachedTitles titles = ReachedTitles.none();
    private @Nullable PlayerAvatar avatar;
    private @Nullable EquippedTitle title;

    protected PlayerLockerAggregate() {
    }

    @Override
    public PlayerLockerIdentifier getId() {
        return lockerId;
    }

    /** Le style doit être au casier ; sans effet si cet avatar est déjà porté. */
    @CommandHandler
    @CreationPolicy(AggregateCreationPolicy.CREATE_IF_MISSING)
    public void handle(PlayerLockerCommand.WearAvatarCommand command) {
        PlayerAvatar next = command.avatar();
        if (next.equals(avatar)) {
            return;
        }
        styles.require(command.playerId(), next.style());
        AggregateLifecycle.apply(new PlayerLockerEvent.PlayerAvatarWornEvent(command.playerId(), next, now()));
    }

    @CommandHandler
    @CreationPolicy(AggregateCreationPolicy.CREATE_IF_MISSING)
    public void handle(PlayerLockerCommand.TakeOffAvatarCommand command) {
        if (avatar == null) {
            return;
        }
        AggregateLifecycle.apply(new PlayerLockerEvent.PlayerAvatarTakenOffEvent(command.playerId(), now()));
    }

    /** Le palier doit être atteint dans son sujet ; sans effet si ce titre est déjà porté. */
    @CommandHandler
    @CreationPolicy(AggregateCreationPolicy.CREATE_IF_MISSING)
    public void handle(PlayerLockerCommand.WearTitleCommand command) {
        EquippedTitle next = command.title();
        if (next.equals(title)) {
            return;
        }
        titles.require(command.playerId(), next);
        AggregateLifecycle.apply(new PlayerLockerEvent.PlayerTitleWornEvent(command.playerId(), next, now()));
    }

    @CommandHandler
    @CreationPolicy(AggregateCreationPolicy.CREATE_IF_MISSING)
    public void handle(PlayerLockerCommand.TakeOffTitleCommand command) {
        if (title == null) {
            return;
        }
        AggregateLifecycle.apply(new PlayerLockerEvent.PlayerTitleTakenOffEvent(command.playerId(), now()));
    }

    @CommandHandler
    @CreationPolicy(AggregateCreationPolicy.CREATE_IF_MISSING)
    public void handle(PlayerLockerCommand.GrantPremiumCosmeticsCommand command) {
        if (styles.premium()) {
            return;
        }
        AggregateLifecycle.apply(new PlayerLockerEvent.PremiumCosmeticsGrantedEvent(command.playerId(), now()));
    }

    @CommandHandler
    @CreationPolicy(AggregateCreationPolicy.CREATE_IF_MISSING)
    public void handle(PlayerLockerCommand.WithdrawPremiumCosmeticsCommand command) {
        if (!styles.premium()) {
            return;
        }
        AggregateLifecycle.apply(new PlayerLockerEvent.PremiumCosmeticsWithdrawnEvent(command.playerId(), now()));
    }

    @CommandHandler
    @CreationPolicy(AggregateCreationPolicy.CREATE_IF_MISSING)
    public void handle(PlayerLockerCommand.AddRewardStyleCommand command) {
        if (styles.rewarded().contains(command.style())) {
            return;
        }
        AggregateLifecycle.apply(new PlayerLockerEvent.RewardStyleAddedEvent(command.playerId(), command.style(),
                now()));
    }

    @CommandHandler
    @CreationPolicy(AggregateCreationPolicy.CREATE_IF_MISSING)
    public void handle(PlayerLockerCommand.AddReachedTitleCommand command) {
        if (titles.contains(command.topicId(), command.tier())) {
            return;
        }
        AggregateLifecycle.apply(new PlayerLockerEvent.ReachedTitleAddedEvent(command.playerId(), command.topicId(),
                command.tier(), now()));
    }

    private static Instant now() {
        return GenericEventMessage.clock.instant();
    }

    @EventSourcingHandler
    void on(PlayerLockerEvent.PlayerAvatarWornEvent event) {
        identify(event);
        this.avatar = event.avatar();
    }

    @EventSourcingHandler
    void on(PlayerLockerEvent.PlayerAvatarTakenOffEvent event) {
        identify(event);
        this.avatar = null;
    }

    @EventSourcingHandler
    void on(PlayerLockerEvent.PlayerTitleWornEvent event) {
        identify(event);
        this.title = event.title();
    }

    @EventSourcingHandler
    void on(PlayerLockerEvent.PlayerTitleTakenOffEvent event) {
        identify(event);
        this.title = null;
    }

    @EventSourcingHandler
    void on(PlayerLockerEvent.PremiumCosmeticsGrantedEvent event) {
        identify(event);
        this.styles = styles.withPremium(true);
    }

    @EventSourcingHandler
    void on(PlayerLockerEvent.PremiumCosmeticsWithdrawnEvent event) {
        identify(event);
        this.styles = styles.withPremium(false);
    }

    @EventSourcingHandler
    void on(PlayerLockerEvent.RewardStyleAddedEvent event) {
        identify(event);
        this.styles = styles.withRewarded(event.style());
    }

    @EventSourcingHandler
    void on(PlayerLockerEvent.ReachedTitleAddedEvent event) {
        identify(event);
        this.titles = titles.with(event.topicId(), event.tier());
    }

    /** Toutes les commandes créent le casier s'il manque : chaque fait peut être le premier. */
    private void identify(PlayerLockerEvent event) {
        this.lockerId = PlayerLockerIdentifier.of(event.playerId());
    }
}
