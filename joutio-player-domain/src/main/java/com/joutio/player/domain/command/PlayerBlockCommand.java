package com.joutio.player.domain.command;

import com.joutio.player.domain.identifier.PlayerBlockIdentifier;
import com.joutio.player.domain.identifier.PlayerIdentifier;
import org.axonframework.modelling.command.TargetAggregateIdentifier;
import org.jmolecules.architecture.cqrs.Command;


/** Bloquer un joueur ou le débloquer ; le BFF pose le joueur authentifié en {@code blockerId}. */
public sealed interface PlayerBlockCommand {

    @Command
    record BlockPlayerCommand(@TargetAggregateIdentifier PlayerBlockIdentifier blockId,
                              PlayerIdentifier blockerId,
                              PlayerIdentifier blockedId) implements PlayerBlockCommand {

        public static BlockPlayerCommand of(PlayerIdentifier blockerId,
                                            PlayerIdentifier blockedId) {
            return new BlockPlayerCommand(
                    PlayerBlockIdentifier.between(blockerId, blockedId),
                    blockerId,
                    blockedId);
        }
    }

    @Command
    record UnblockPlayerCommand(@TargetAggregateIdentifier PlayerBlockIdentifier blockId,
                                PlayerIdentifier blockerId,
                                PlayerIdentifier blockedId) implements PlayerBlockCommand {

        public static UnblockPlayerCommand of(PlayerIdentifier blockerId,
                                              PlayerIdentifier blockedId) {
            return new UnblockPlayerCommand(
                    PlayerBlockIdentifier.between(blockerId, blockedId),
                    blockerId,
                    blockedId);
        }
    }
}
