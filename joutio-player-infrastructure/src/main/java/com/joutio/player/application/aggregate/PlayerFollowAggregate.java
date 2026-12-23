package com.joutio.player.application.aggregate;

import com.joutio.player.application.port.out.PlayerBlocksPort;
import com.joutio.player.domain.command.PlayerFollowCommand;
import com.joutio.player.domain.event.PlayerFollowEvent;
import com.joutio.player.domain.exception.PlayerRelationProblems;
import com.joutio.player.domain.identifier.PlayerFollowIdentifier;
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
 * Le suivi d'un joueur par un autre ({@code follow:<suiveur>:<suivi>}). Non destructif : ne plus suivre repasse
 * {@code followed} à faux, si bien que suivre, ne plus suivre et suivre à nouveau sont idempotents et sans course. Se
 * suivre soi-même est refusé ; l'existence de la cible n'est pas vérifiée (un joueur inconnu reste invisible).
 */
@Aggregate
public class PlayerFollowAggregate implements AggregateRoot<PlayerFollowAggregate, PlayerFollowIdentifier> {

    @AggregateIdentifier
    private PlayerFollowIdentifier followId;
    private boolean followed;

    protected PlayerFollowAggregate() {
    }

    @Override
    public PlayerFollowIdentifier getId() {
        return followId;
    }

    /**
     * Refusé entre deux joueurs en relation de blocage, dans un sens ou dans l'autre, d'un refus générique qui ne dit
     * pas qui a bloqué qui ; les blocages sont lus côté commande ({@code blocks}).
     */
    @CommandHandler
    @CreationPolicy(AggregateCreationPolicy.CREATE_IF_MISSING)
    public void handle(PlayerFollowCommand.FollowPlayerCommand command, PlayerBlocksPort blocks) {
        if (command.followerId().equals(command.followedId())) {
            throw new PlayerRelationProblems.CannotFollowSelfProblem(command.followerId());
        }
        if (followed) {
            return;
        }
        if (blocks.blocks(command.followerId(), command.followedId()) || blocks.blocks(command.followedId(), command.followerId())) {
            throw new PlayerRelationProblems.PlayerUnavailableProblem(command.followedId());
        }
        AggregateLifecycle.apply(
                new PlayerFollowEvent.PlayerFollowedEvent(
                        command.followerId(),
                        command.followedId(),
                        GenericEventMessage.clock.instant())
        );
    }

    @CommandHandler
    @CreationPolicy(AggregateCreationPolicy.CREATE_IF_MISSING)
    public void handle(PlayerFollowCommand.UnfollowPlayerCommand command) {
        if (!followed) {
            return;
        }
        AggregateLifecycle.apply(new PlayerFollowEvent.PlayerUnfollowedEvent(
                command.followerId(),
                command.followedId(),
                GenericEventMessage.clock.instant()));
    }

    @EventSourcingHandler
    void on(PlayerFollowEvent.PlayerFollowedEvent event) {
        this.followId = PlayerFollowIdentifier.between(event.followerId(), event.followedId());
        this.followed = true;
    }

    @EventSourcingHandler
    void on(PlayerFollowEvent.PlayerUnfollowedEvent event) {
        this.followed = false;
    }
}
