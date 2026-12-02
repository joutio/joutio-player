package com.joutio.player.domain.command;

import org.axonframework.modelling.command.TargetAggregateIdentifier;

/**
 * Suivre un joueur ou ne plus le suivre. Le suivi est identifié par {@code follow:followerId:followedId}
 * ({@link #followId}) : le BFF pose le joueur authentifié en {@code followerId}, aucun autre ne peut viser ce suivi.
 */
public interface PlayerFollowCommand {

    static String followId(String followerId, String followedId) {
        return "follow:" + followerId + ":" + followedId;
    }

    record FollowPlayerCommand(@TargetAggregateIdentifier String followId, String followerId, String followedId)
            implements PlayerFollowCommand {

        public static FollowPlayerCommand of(String followerId, String followedId) {
            return new FollowPlayerCommand(PlayerFollowCommand.followId(followerId, followedId), followerId, followedId);
        }
    }

    record UnfollowPlayerCommand(@TargetAggregateIdentifier String followId, String followerId, String followedId)
            implements PlayerFollowCommand {

        public static UnfollowPlayerCommand of(String followerId, String followedId) {
            return new UnfollowPlayerCommand(PlayerFollowCommand.followId(followerId, followedId), followerId,
                    followedId);
        }
    }
}
