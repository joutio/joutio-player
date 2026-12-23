package com.joutio.player.domain.command;

import com.joutio.player.domain.identifier.PlayerIdentifier;
import com.joutio.player.domain.identifier.PlayerTopicFollowIdentifier;
import com.joutio.player.domain.identifier.TopicIdentifier;
import org.axonframework.modelling.command.TargetAggregateIdentifier;
import org.jmolecules.architecture.cqrs.Command;


/** Suivre un sujet ou ne plus le suivre ; le BFF pose le joueur authentifié en {@code playerId}. */
public sealed interface PlayerTopicFollowCommand {

    @Command
    record FollowTopicCommand(@TargetAggregateIdentifier PlayerTopicFollowIdentifier topicFollowId,
                              PlayerIdentifier playerId,
                              TopicIdentifier topicId) implements PlayerTopicFollowCommand {

        public static FollowTopicCommand of(PlayerIdentifier playerId,
                                            TopicIdentifier topicId) {
            return new FollowTopicCommand(
                    PlayerTopicFollowIdentifier.between(playerId, topicId),
                    playerId,
                    topicId);
        }
    }

    @Command
    record UnfollowTopicCommand(@TargetAggregateIdentifier PlayerTopicFollowIdentifier topicFollowId,
                                PlayerIdentifier playerId,
                                TopicIdentifier topicId) implements PlayerTopicFollowCommand {

        public static UnfollowTopicCommand of(PlayerIdentifier playerId,
                                              TopicIdentifier topicId) {
            return new UnfollowTopicCommand(
                    PlayerTopicFollowIdentifier.between(playerId, topicId),
                    playerId,
                    topicId);
        }
    }
}
