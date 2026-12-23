package com.joutio.player.domain.command;

import com.joutio.player.domain.identifier.PlayerFollowIdentifier;
import com.joutio.player.domain.identifier.PlayerIdentifier;
import org.axonframework.modelling.command.TargetAggregateIdentifier;
import org.jmolecules.architecture.cqrs.Command;


/** Suivre un joueur ou ne plus le suivre ; le BFF pose le joueur authentifié en {@code followerId}. */
public sealed interface PlayerFollowCommand {

    @Command
    record FollowPlayerCommand(@TargetAggregateIdentifier PlayerFollowIdentifier followId,
                               PlayerIdentifier followerId,
                               PlayerIdentifier followedId) implements PlayerFollowCommand {

        public static FollowPlayerCommand of(PlayerIdentifier followerId,
                                             PlayerIdentifier followedId) {
            return new FollowPlayerCommand(
                    PlayerFollowIdentifier.between(followerId, followedId),
                    followerId,
                    followedId);
        }
    }

    @Command
    record UnfollowPlayerCommand(@TargetAggregateIdentifier PlayerFollowIdentifier followId,
                                 PlayerIdentifier followerId,
                                 PlayerIdentifier followedId) implements PlayerFollowCommand {

        public static UnfollowPlayerCommand of(PlayerIdentifier followerId,
                                               PlayerIdentifier followedId) {
            return new UnfollowPlayerCommand(
                    PlayerFollowIdentifier.between(followerId, followedId),
                    followerId,
                    followedId);
        }
    }
}
