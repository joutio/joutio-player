package com.joutio.player.application.handler.event;

import com.joutio.identity.domain.event.UserEvent;
import com.joutio.player.domain.command.PlayerProfileCommand.CreatePlayerProfileCommand;
import com.joutio.player.domain.model.PseudonymGenerator;
import org.axonframework.commandhandling.gateway.CommandGateway;
import org.axonframework.config.ProcessingGroup;
import org.axonframework.eventhandling.EventHandler;
import org.springframework.stereotype.Component;

/**
 * Crée le profil public d'un joueur à son inscription (identity). La création est idempotente dans l'agrégat : un
 * rejeu ne lit aucun read model et n'émet rien de plus.
 */
@Component
@ProcessingGroup("player-registration")
public class PlayerRegistrationHandler {

    private final CommandGateway commandGateway;

    public PlayerRegistrationHandler(CommandGateway commandGateway) {
        this.commandGateway = commandGateway;
    }

    @EventHandler
    public void on(UserEvent.UserRegisteredEvent event) {
        commandGateway.send(CreatePlayerProfileCommand.of(event.userId(), PseudonymGenerator.generate(event.userId(), 0)));
    }
}
