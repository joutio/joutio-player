package com.joutio.player.application.handler.event;

import com.joutio.game.domain.event.GameEvent;
import com.joutio.microservice.core.domain.constant.JoutioConstants;
import com.joutio.player.domain.port.in.PresenceUseCase;
import org.axonframework.config.ProcessingGroup;
import org.axonframework.eventhandling.EventHandler;
import org.springframework.stereotype.Component;

import java.util.stream.Stream;

/**
 * La partie en cours de la présence : un joueur humain passe « en partie » à la création de sa partie, et en sort à sa
 * fin ou à son annulation.
 */
@Component
@ProcessingGroup("presence-game")
public class PresenceGameHandler {

    private final PresenceUseCase presence;

    public PresenceGameHandler(PresenceUseCase presence) {
        this.presence = presence;
    }

    @EventHandler
    public void on(GameEvent.GameCreatedEvent event) {
        Stream.of(event.player1Id(), event.player2Id())
                .filter(userId -> userId != null && !JoutioConstants.SYSTEM_USER_ID.equals(userId))
                .forEach(userId -> presence.gameStarted(userId, event.gameId()));
    }

    @EventHandler
    public void on(GameEvent.GameEndedEvent event) {
        presence.gameEnded(event.gameId());
    }

    @EventHandler
    public void on(GameEvent.GameCancelledEvent event) {
        presence.gameEnded(event.gameId());
    }
}
