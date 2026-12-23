package com.joutio.player.application.aggregate;

import com.joutio.player.domain.command.PlayerBlockCommand;
import com.joutio.player.domain.event.PlayerBlockEvent;
import com.joutio.player.domain.exception.PlayerRelationProblems;
import com.joutio.player.domain.identifier.PlayerBlockIdentifier;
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
 * Le blocage d'un joueur par un autre ({@code block:<bloqueur>:<bloqué>}). Non destructif et idempotent, comme le
 * suivi ; se bloquer soi-même est refusé.
 */
@Aggregate
public class PlayerBlockAggregate implements AggregateRoot<PlayerBlockAggregate, PlayerBlockIdentifier> {

    @AggregateIdentifier
    private PlayerBlockIdentifier blockId;
    private boolean blocked;

    protected PlayerBlockAggregate() {
    }

    @Override
    public PlayerBlockIdentifier getId() {
        return blockId;
    }

    @CommandHandler
    @CreationPolicy(AggregateCreationPolicy.CREATE_IF_MISSING)
    public void handle(PlayerBlockCommand.BlockPlayerCommand command) {
        if (command.blockerId().equals(command.blockedId())) {
            throw new PlayerRelationProblems.CannotBlockSelfProblem(command.blockerId());
        }
        if (blocked) {
            return;
        }
        AggregateLifecycle.apply(new PlayerBlockEvent.PlayerBlockedEvent(
                command.blockerId(),
                command.blockedId(),
                GenericEventMessage.clock.instant()));
    }

    @CommandHandler
    @CreationPolicy(AggregateCreationPolicy.CREATE_IF_MISSING)
    public void handle(PlayerBlockCommand.UnblockPlayerCommand command) {
        if (!blocked) {
            return;
        }
        AggregateLifecycle.apply(new PlayerBlockEvent.PlayerUnblockedEvent(
                command.blockerId(),
                command.blockedId(),
                GenericEventMessage.clock.instant()));
    }

    @EventSourcingHandler
    void on(PlayerBlockEvent.PlayerBlockedEvent event) {
        this.blockId = PlayerBlockIdentifier.between(event.blockerId(), event.blockedId());
        this.blocked = true;
    }

    @EventSourcingHandler
    void on(PlayerBlockEvent.PlayerUnblockedEvent event) {
        this.blocked = false;
    }
}
