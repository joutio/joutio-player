package com.joutio.player.application.handler.event;

import com.joutio.player.domain.command.PlayerPresenceCommand.MarkPlayerInGameCommand;
import com.joutio.player.domain.command.PlayerPresenceCommand.MarkPlayerOutOfGameCommand;
import com.joutio.player.domain.identifier.GameIdentifier;
import com.joutio.player.domain.identifier.PlayerIdentifier;
import com.joutio.player.domain.port.out.PlayerPresenceRepositoryPort;
import com.joutio.game.domain.event.GameEvent;
import com.joutio.microservice.core.domain.constant.JoutioConstants;
import org.axonframework.commandhandling.gateway.CommandGateway;
import org.axonframework.config.ProcessingGroup;
import org.axonframework.eventhandling.EventHandler;
import org.springframework.stereotype.Component;

import java.time.Instant;
import java.util.stream.Stream;

/**
 * La partie en cours de la présence : un joueur humain entre en partie à sa création et en sort à sa fin. Une partie
 * annulée ne nomme pas ses joueurs : ils sont retrouvés dans le read model de la présence.
 */
@Component
@ProcessingGroup("presence-game")
public class PlayerPresenceGameHandler {

    private final CommandGateway commandGateway;
    private final PlayerPresenceRepositoryPort presences;

    public PlayerPresenceGameHandler(CommandGateway commandGateway, PlayerPresenceRepositoryPort presences) {
        this.commandGateway = commandGateway;
        this.presences = presences;
    }

    @EventHandler
    public void on(GameEvent.GameCreatedEvent event) {
        GameIdentifier gameId = new GameIdentifier(event.gameId().value());
        humans(event.player1Id(), event.player2Id())
                .forEach(playerId -> commandGateway.send(MarkPlayerInGameCommand.of(playerId, gameId, event.createdAt())));
    }

    @EventHandler
    public void on(GameEvent.GameEndedEvent event) {
        GameIdentifier gameId = new GameIdentifier(event.gameId().value());
        humans(event.player1Id(), event.player2Id())
                .forEach(playerId -> commandGateway.send(MarkPlayerOutOfGameCommand.of(playerId, gameId, event.endedAt())));
    }

    @EventHandler
    public void on(GameEvent.GameCancelledEvent event) {
        GameIdentifier gameId = new GameIdentifier(event.gameId().value());
        Instant cancelledAt = event.cancelledAt();
        presences.findPlayersInGame(gameId)
                .forEach(playerId -> commandGateway.send(MarkPlayerOutOfGameCommand.of(playerId, gameId, cancelledAt)));
    }

    private static Stream<PlayerIdentifier> humans(com.joutio.game.domain.identifier.PlayerIdentifier... players) {
        return Stream.of(players)
                .filter(player -> !JoutioConstants.SYSTEM_USER_ID.equals(player.value()))
                .map(player -> new PlayerIdentifier(player.value()));
    }
}
