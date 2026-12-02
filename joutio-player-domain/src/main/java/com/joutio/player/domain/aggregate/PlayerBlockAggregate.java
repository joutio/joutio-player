package com.joutio.player.domain.aggregate;

import com.joutio.player.domain.command.PlayerBlockCommand;
import com.joutio.player.domain.event.PlayerBlockEvent;
import com.joutio.player.domain.exception.RelationProblems;
import org.axonframework.commandhandling.CommandHandler;
import org.axonframework.eventsourcing.EventSourcingHandler;
import org.axonframework.modelling.command.AggregateCreationPolicy;
import org.axonframework.modelling.command.AggregateIdentifier;
import org.axonframework.modelling.command.AggregateLifecycle;
import org.axonframework.modelling.command.CreationPolicy;
import org.axonframework.spring.stereotype.Aggregate;

import java.time.Instant;

/**
 * Le blocage d'un joueur par un autre, identifié par {@code block:blockerId:blockedId}. Comme le suivi, non destructif :
 * bloquer et débloquer sont idempotents et sans course.
 */
@Aggregate
public class PlayerBlockAggregate {

    @AggregateIdentifier
    private String blockId;
    private boolean blocked;

    protected PlayerBlockAggregate() {
    }

    @CommandHandler
    @CreationPolicy(AggregateCreationPolicy.CREATE_IF_MISSING)
    public void handle(PlayerBlockCommand.BlockPlayerCommand command) {
        if (command.blockerId().equals(command.blockedId())) {
            throw new RelationProblems.CannotBlockSelfProblem(command.blockerId());
        }
        if (!blocked) {
            AggregateLifecycle.apply(new PlayerBlockEvent.PlayerBlockedEvent(command.blockerId(), command.blockedId(),
                    Instant.now()));
        }
    }

    @CommandHandler
    @CreationPolicy(AggregateCreationPolicy.CREATE_IF_MISSING)
    public void handle(PlayerBlockCommand.UnblockPlayerCommand command) {
        if (blocked) {
            AggregateLifecycle.apply(new PlayerBlockEvent.PlayerUnblockedEvent(command.blockerId(),
                    command.blockedId(), Instant.now()));
        }
    }

    @EventSourcingHandler
    void on(PlayerBlockEvent.PlayerBlockedEvent event) {
        this.blockId = PlayerBlockCommand.blockId(event.blockerId(), event.blockedId());
        this.blocked = true;
    }

    @EventSourcingHandler
    void on(PlayerBlockEvent.PlayerUnblockedEvent event) {
        this.blocked = false;
    }
}
