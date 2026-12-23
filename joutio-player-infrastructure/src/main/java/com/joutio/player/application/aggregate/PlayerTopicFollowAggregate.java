package com.joutio.player.application.aggregate;

import com.joutio.player.domain.command.PlayerTopicFollowCommand;
import com.joutio.player.domain.event.PlayerTopicFollowEvent;
import com.joutio.player.domain.identifier.PlayerTopicFollowIdentifier;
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
 * Le suivi d'un sujet par un joueur ({@code topic-follow:<joueur>:<sujet>}). Non destructif et idempotent, comme le
 * suivi d'un joueur ; l'existence du sujet n'est pas vérifiée (un sujet inconnu reste invisible).
 */
@Aggregate
public class PlayerTopicFollowAggregate implements AggregateRoot<PlayerTopicFollowAggregate, PlayerTopicFollowIdentifier> {

    @AggregateIdentifier
    private PlayerTopicFollowIdentifier topicFollowId;
    private boolean followed;

    protected PlayerTopicFollowAggregate() {
    }

    @Override
    public PlayerTopicFollowIdentifier getId() {
        return topicFollowId;
    }

    @CommandHandler
    @CreationPolicy(AggregateCreationPolicy.CREATE_IF_MISSING)
    public void handle(PlayerTopicFollowCommand.FollowTopicCommand command) {
        if (followed) {
            return;
        }
        AggregateLifecycle.apply(new PlayerTopicFollowEvent.TopicFollowedEvent(
                command.playerId(),
                command.topicId(),
                GenericEventMessage.clock.instant()));
    }

    @CommandHandler
    @CreationPolicy(AggregateCreationPolicy.CREATE_IF_MISSING)
    public void handle(PlayerTopicFollowCommand.UnfollowTopicCommand command) {
        if (!followed) {
            return;
        }
        AggregateLifecycle.apply(new PlayerTopicFollowEvent.TopicUnfollowedEvent(
                command.playerId(),
                command.topicId(),
                GenericEventMessage.clock.instant()));
    }

    @EventSourcingHandler
    void on(PlayerTopicFollowEvent.TopicFollowedEvent event) {
        this.topicFollowId = PlayerTopicFollowIdentifier.between(event.playerId(), event.topicId());
        this.followed = true;
    }

    @EventSourcingHandler
    void on(PlayerTopicFollowEvent.TopicUnfollowedEvent event) {
        this.followed = false;
    }
}
