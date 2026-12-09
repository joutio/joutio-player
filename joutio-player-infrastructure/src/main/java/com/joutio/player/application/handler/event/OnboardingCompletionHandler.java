package com.joutio.player.application.handler.event;

import com.joutio.player.domain.command.PlayerSettingsCommand.CompleteOnboardingCommand;
import com.joutio.player.domain.identifier.PlayerIdentifier;
import com.joutio.game.domain.event.GameEvent;
import com.joutio.microservice.core.domain.constant.JoutioConstants;
import org.axonframework.commandhandling.gateway.CommandGateway;
import org.axonframework.config.ProcessingGroup;
import org.axonframework.eventhandling.EventHandler;
import org.springframework.stereotype.Component;

/**
 * La première partie humaine terminée vaut onboarding implicite : un joueur invité dans une salle privée a joué avant
 * de voir le parcours, il n'en a plus besoin. Un entraînement contre le bot ne compte pas ; une partie annulée n'émet
 * pas de {@code GameEndedEvent}. La commande est idempotente.
 */
@Component
@ProcessingGroup("onboarding-completion")
public class OnboardingCompletionHandler {

    private final CommandGateway commandGateway;

    public OnboardingCompletionHandler(CommandGateway commandGateway) {
        this.commandGateway = commandGateway;
    }

    @EventHandler
    public void on(GameEvent.GameEndedEvent event) {
        if (isBot(event.player1Id()) || isBot(event.player2Id())) {
            return;
        }
        complete(event.player1Id(), event);
        complete(event.player2Id(), event);
    }

    private void complete(com.joutio.game.domain.identifier.PlayerIdentifier player, GameEvent.GameEndedEvent event) {
        PlayerIdentifier playerId = new PlayerIdentifier(player.value());
        commandGateway.send(CompleteOnboardingCommand.of(playerId, event.endedAt()));
    }

    private static boolean isBot(com.joutio.game.domain.identifier.PlayerIdentifier player) {
        return JoutioConstants.SYSTEM_USER_ID.equals(player.value());
    }
}
