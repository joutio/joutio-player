package com.joutio.player.domain.aggregate;

import com.joutio.player.domain.command.PlayerFollowCommand;
import com.joutio.player.domain.event.PlayerFollowEvent;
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
 * Le suivi d'un joueur par un autre, identifié par {@code follow:followerId:followedId}. Non destructif : ne plus
 * suivre repasse {@code followed} à faux, si bien que suivre, ne plus suivre et suivre à nouveau sont idempotents et
 * sans course (Axon sérialise les commandes d'un même agrégat). L'existence de la cible n'est pas vérifiée : un joueur
 * inconnu n'a pas de profil et reste invisible.
 */
@Aggregate
public class PlayerFollowAggregate {

    @AggregateIdentifier
    private String followId;
    private boolean followed;

    protected PlayerFollowAggregate() {
    }

    @CommandHandler
    @CreationPolicy(AggregateCreationPolicy.CREATE_IF_MISSING)
    public void handle(PlayerFollowCommand.FollowPlayerCommand command) {
        if (command.followerId().equals(command.followedId())) {
            throw new RelationProblems.CannotFollowSelfProblem(command.followerId());
        }
        if (!followed) {
            AggregateLifecycle.apply(new PlayerFollowEvent.PlayerFollowedEvent(command.followerId(),
                    command.followedId(), Instant.now()));
        }
    }

    @CommandHandler
    @CreationPolicy(AggregateCreationPolicy.CREATE_IF_MISSING)
    public void handle(PlayerFollowCommand.UnfollowPlayerCommand command) {
        if (followed) {
            AggregateLifecycle.apply(new PlayerFollowEvent.PlayerUnfollowedEvent(command.followerId(),
                    command.followedId(), Instant.now()));
        }
    }

    @EventSourcingHandler
    void on(PlayerFollowEvent.PlayerFollowedEvent event) {
        this.followId = PlayerFollowCommand.followId(event.followerId(), event.followedId());
        this.followed = true;
    }

    @EventSourcingHandler
    void on(PlayerFollowEvent.PlayerUnfollowedEvent event) {
        this.followed = false;
    }
}
