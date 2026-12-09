package com.joutio.player.application.handler.event;

import com.joutio.player.domain.command.PlayerFollowCommand.UnfollowPlayerCommand;
import com.joutio.player.domain.event.PlayerBlockEvent;
import org.axonframework.commandhandling.gateway.CommandGateway;
import org.axonframework.config.ProcessingGroup;
import org.axonframework.eventhandling.EventHandler;
import org.springframework.stereotype.Component;

/**
 * Un blocage retire les abonnements entre les deux joueurs, dans les deux sens. Le désabonnement est idempotent : il est
 * envoyé sans lire le read model.
 */
@Component
@ProcessingGroup("block-unfollow")
public class BlockUnfollowHandler {

    private final CommandGateway commandGateway;

    public BlockUnfollowHandler(CommandGateway commandGateway) {
        this.commandGateway = commandGateway;
    }

    @EventHandler
    public void on(PlayerBlockEvent.PlayerBlockedEvent event) {
        commandGateway.send(UnfollowPlayerCommand.of(event.blockerId(), event.blockedId(), event.blockedAt()));
        commandGateway.send(UnfollowPlayerCommand.of(event.blockedId(), event.blockerId(), event.blockedAt()));
    }
}
