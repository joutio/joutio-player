package com.joutio.player.application.aggregate;

import com.joutio.player.domain.command.PlayerPresenceCommand;
import com.joutio.player.domain.event.PlayerPresenceEvent;
import com.joutio.player.domain.identifier.GameIdentifier;
import com.joutio.player.domain.identifier.PlayerPresenceIdentifier;
import com.joutio.player.domain.model.PlayerPresenceStatus;
import org.axonframework.eventhandling.GenericEventMessage;
import org.axonframework.commandhandling.CommandHandler;
import org.axonframework.eventsourcing.EventSourcingHandler;
import org.axonframework.modelling.command.AggregateCreationPolicy;
import org.axonframework.modelling.command.AggregateIdentifier;
import org.axonframework.modelling.command.AggregateLifecycle;
import org.axonframework.modelling.command.CreationPolicy;
import org.axonframework.spring.stereotype.Aggregate;
import org.jmolecules.ddd.types.AggregateRoot;

/**
 * La présence d'un joueur ({@code presence:<joueur>}) : en ligne, en partie ou hors ligne. Le BFF la met en ligne et
 * hors ligne ; les parties de game la mettent en partie et hors partie. Un flux long : le cache
 * ({@code playerPresenceAggregateCache}), comme celui de game, évite de le rejouer à chaque commande.
 */
@Aggregate(cache = "playerPresenceAggregateCache")
public class PlayerPresenceAggregate implements AggregateRoot<PlayerPresenceAggregate, PlayerPresenceIdentifier> {

    @AggregateIdentifier
    private PlayerPresenceIdentifier presenceId;
    private PlayerPresenceStatus status = PlayerPresenceStatus.OFFLINE;
    private GameIdentifier gameId;

    protected PlayerPresenceAggregate() {
    }

    @Override
    public PlayerPresenceIdentifier getId() {
        return presenceId;
    }

    /** Sans effet si le joueur est déjà en ligne ou en partie. */
    @CommandHandler
    @CreationPolicy(AggregateCreationPolicy.CREATE_IF_MISSING)
    public void handle(PlayerPresenceCommand.MarkPlayerOnlineCommand command) {
        if (status != PlayerPresenceStatus.OFFLINE) {
            return;
        }
        AggregateLifecycle.apply(new PlayerPresenceEvent.PlayerWentOnlineEvent(
                command.playerId(),
                GenericEventMessage.clock.instant()));
    }

    /** Sans effet hors ligne. */
    @CommandHandler
    @CreationPolicy(AggregateCreationPolicy.CREATE_IF_MISSING)
    public void handle(PlayerPresenceCommand.MarkPlayerOfflineCommand command) {
        if (status == PlayerPresenceStatus.OFFLINE) {
            return;
        }
        AggregateLifecycle.apply(new PlayerPresenceEvent.PlayerWentOfflineEvent(
                command.playerId(),
                GenericEventMessage.clock.instant()));
    }

    /** Sans effet hors ligne, ou si la partie est déjà celle en cours. */
    @CommandHandler
    @CreationPolicy(AggregateCreationPolicy.CREATE_IF_MISSING)
    public void handle(PlayerPresenceCommand.MarkPlayerInGameCommand command) {
        if (status == PlayerPresenceStatus.OFFLINE || command.gameId().equals(gameId)) {
            return;
        }
        AggregateLifecycle.apply(new PlayerPresenceEvent.PlayerWentInGameEvent(
                command.playerId(),
                command.gameId(),
                GenericEventMessage.clock.instant()));
    }

    /** Sans effet si ce n'est pas la partie en cours. */
    @CommandHandler
    @CreationPolicy(AggregateCreationPolicy.CREATE_IF_MISSING)
    public void handle(PlayerPresenceCommand.MarkPlayerOutOfGameCommand command) {
        if (!command.gameId().equals(gameId)) {
            return;
        }
        AggregateLifecycle.apply(new PlayerPresenceEvent.PlayerWentOutOfGameEvent(
                command.playerId(),
                command.gameId(),
                GenericEventMessage.clock.instant()));
    }

    @EventSourcingHandler
    void on(PlayerPresenceEvent.PlayerWentOnlineEvent event) {
        this.presenceId = PlayerPresenceIdentifier.of(event.playerId());
        this.status = PlayerPresenceStatus.ONLINE;
    }

    @EventSourcingHandler
    void on(PlayerPresenceEvent.PlayerWentInGameEvent event) {
        this.status = PlayerPresenceStatus.IN_GAME;
        this.gameId = event.gameId();
    }

    @EventSourcingHandler
    void on(PlayerPresenceEvent.PlayerWentOutOfGameEvent event) {
        this.status = PlayerPresenceStatus.ONLINE;
        this.gameId = null;
    }

    @EventSourcingHandler
    void on(PlayerPresenceEvent.PlayerWentOfflineEvent event) {
        this.status = PlayerPresenceStatus.OFFLINE;
        this.gameId = null;
    }
}
