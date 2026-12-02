package com.joutio.player.domain.command;

import org.axonframework.modelling.command.TargetAggregateIdentifier;

/**
 * Bloquer un joueur ou le débloquer. Le blocage est identifié par {@code block:blockerId:blockedId}
 * ({@link #blockId}) : le BFF pose le joueur authentifié en {@code blockerId}.
 */
public interface PlayerBlockCommand {

    static String blockId(String blockerId, String blockedId) {
        return "block:" + blockerId + ":" + blockedId;
    }

    record BlockPlayerCommand(@TargetAggregateIdentifier String blockId, String blockerId, String blockedId)
            implements PlayerBlockCommand {

        public static BlockPlayerCommand of(String blockerId, String blockedId) {
            return new BlockPlayerCommand(PlayerBlockCommand.blockId(blockerId, blockedId), blockerId, blockedId);
        }
    }

    record UnblockPlayerCommand(@TargetAggregateIdentifier String blockId, String blockerId, String blockedId)
            implements PlayerBlockCommand {

        public static UnblockPlayerCommand of(String blockerId, String blockedId) {
            return new UnblockPlayerCommand(PlayerBlockCommand.blockId(blockerId, blockedId), blockerId, blockedId);
        }
    }
}
