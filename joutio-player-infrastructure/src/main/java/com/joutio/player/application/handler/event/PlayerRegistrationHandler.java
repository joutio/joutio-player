package com.joutio.player.application.handler.event;

import com.joutio.player.domain.command.PlayerProfileCommand.CreatePlayerProfileCommand;
import com.joutio.player.domain.identifier.PlayerIdentifier;
import com.joutio.player.domain.model.PseudonymGenerator;
import com.joutio.identity.domain.event.UserEvent;
import org.axonframework.commandhandling.gateway.CommandGateway;
import org.axonframework.config.ProcessingGroup;
import org.axonframework.eventhandling.EventHandler;
import org.springframework.stereotype.Component;

/**
 * Crée le profil public d'un joueur à son inscription (identity), avec un pseudonyme proposé par le générateur
 * (déterministe : un rejeu propose le même). La création est idempotente.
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
        PlayerIdentifier playerId = new PlayerIdentifier(event.userId().value());
        String proposed = PseudonymGenerator.generate(playerId.value(), 0);
        commandGateway.send(CreatePlayerProfileCommand.of(playerId, proposed, event.createdAt()));
    }
}
