package com.joutio.player.domain.aggregate;

import com.joutio.player.domain.command.PlayerPresenceCommand;
import com.joutio.player.domain.entity.PlayerConnectionEntity;
import com.joutio.player.domain.event.PlayerPresenceEvent;
import com.joutio.player.domain.identifier.GameIdentifier;
import com.joutio.player.domain.identifier.PlayerIdentifier;
import com.joutio.player.domain.identifier.PlayerPresenceIdentifier;
import com.joutio.player.domain.identifier.PlayerConnectionIdentifier;
import org.axonframework.commandhandling.CommandHandler;
import org.axonframework.eventsourcing.EventSourcingHandler;
import org.axonframework.modelling.command.AggregateCreationPolicy;
import org.axonframework.modelling.command.AggregateIdentifier;
import org.axonframework.modelling.command.AggregateLifecycle;
import org.axonframework.modelling.command.CreationPolicy;
import org.axonframework.spring.stereotype.Aggregate;
import org.jmolecules.ddd.types.AggregateRoot;

import java.util.HashMap;
import java.util.Map;

/**
 * La présence d'un joueur ({@code presence:<joueur>}), pilotée par le BFF : en ligne tant qu'il garde une connexion
 * (appareil, onglet), en partie si une partie est en cours, hors ligne à la fermeture de sa dernière connexion. Un flux long : le
 * cache ({@code playerPresenceAggregateCache}), comme celui de game, évite de le rejouer à chaque commande.
 */
@Aggregate(cache = "playerPresenceAggregateCache")
public class PlayerPresenceAggregate implements AggregateRoot<PlayerPresenceAggregate, PlayerPresenceIdentifier> {

    @AggregateIdentifier
    private PlayerPresenceIdentifier presenceId;
    private PlayerIdentifier playerId;
    private final Map<PlayerConnectionIdentifier, PlayerConnectionEntity> connections = new HashMap<>();
    private GameIdentifier gameId;

    protected PlayerPresenceAggregate() {
    }

    @Override
    public PlayerPresenceIdentifier getId() {
        return presenceId;
    }

    @CommandHandler
    @CreationPolicy(AggregateCreationPolicy.CREATE_IF_MISSING)
    public void handle(PlayerPresenceCommand.ConnectPlayerCommand command) {
        if (connections.containsKey(command.connectionId())) {
            return;
        }
        boolean wasOffline = connections.isEmpty();

        AggregateLifecycle.apply(new PlayerPresenceEvent.PlayerConnectedEvent(
                command.playerId(),
                command.connectionId(),
                command.connectedAt()));
        if (wasOffline) {
            AggregateLifecycle.apply(new PlayerPresenceEvent.PlayerWentOnlineEvent(
                    command.playerId(),
                    command.connectedAt()));
        }
    }

    @CommandHandler
    @CreationPolicy(AggregateCreationPolicy.CREATE_IF_MISSING)
    public void handle(PlayerPresenceCommand.DisconnectPlayerCommand command) {
        if (!connections.containsKey(command.connectionId())) {
            return;
        }

        AggregateLifecycle.apply(new PlayerPresenceEvent.PlayerDisconnectedEvent(
                command.playerId(),
                command.connectionId(),
                command.disconnectedAt()));
        if (connections.isEmpty()) {
            AggregateLifecycle.apply(new PlayerPresenceEvent.PlayerWentOfflineEvent(
                    command.playerId(),
                    command.disconnectedAt()));
        }
    }

    /** Sans effet hors ligne, ou si la partie est déjà celle en cours. */
    @CommandHandler
    @CreationPolicy(AggregateCreationPolicy.CREATE_IF_MISSING)
    public void handle(PlayerPresenceCommand.StartPlayerGameCommand command) {
        if (connections.isEmpty() || command.gameId().equals(gameId)) {
            return;
        }
        AggregateLifecycle.apply(new PlayerPresenceEvent.PlayerWentInGameEvent(
                command.playerId(),
                command.gameId(),
                command.startedAt()));
    }

    /** Sans effet si ce n'est pas la partie en cours. */
    @CommandHandler
    @CreationPolicy(AggregateCreationPolicy.CREATE_IF_MISSING)
    public void handle(PlayerPresenceCommand.EndPlayerGameCommand command) {
        if (!command.gameId().equals(gameId)) {
            return;
        }
        AggregateLifecycle.apply(new PlayerPresenceEvent.PlayerWentOutOfGameEvent(
                command.playerId(),
                command.gameId(),
                command.endedAt()));
    }

    @EventSourcingHandler
    void on(PlayerPresenceEvent.PlayerConnectedEvent event) {
        identify(event);
        connections.put(event.connectionId(), new PlayerConnectionEntity(event.connectionId(), event.connectedAt()));
    }

    @EventSourcingHandler
    void on(PlayerPresenceEvent.PlayerDisconnectedEvent event) {
        connections.remove(event.connectionId());
    }

    @EventSourcingHandler
    void on(PlayerPresenceEvent.PlayerWentOutOfGameEvent event) {
        this.gameId = null;
    }

    @EventSourcingHandler
    void on(PlayerPresenceEvent.PlayerWentInGameEvent event) {
        this.gameId = event.gameId();
    }

    @EventSourcingHandler
    void on(PlayerPresenceEvent.PlayerWentOfflineEvent event) {
        this.gameId = null;
    }

    private void identify(PlayerPresenceEvent event) {
        this.playerId = event.playerId();
        this.presenceId = PlayerPresenceIdentifier.of(event.playerId());
    }
}
