package com.joutio.player.application.handler.event;

import com.joutio.game.domain.event.GameEvent;
import com.joutio.microservice.core.domain.constant.JoutioConstants;
import com.joutio.player.domain.command.PlayerSettingsCommand.CompleteOnboardingCommand;
import org.axonframework.commandhandling.gateway.CommandGateway;
import org.axonframework.config.ProcessingGroup;
import org.axonframework.eventhandling.EventHandler;
import org.springframework.stereotype.Component;

import java.util.stream.Stream;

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
        Stream.of(event.player1Id(), event.player2Id()).forEach(userId ->
                commandGateway.send(CompleteOnboardingCommand.of(userId, event.endedAt())));
    }

    private static boolean isBot(String userId) {
        return userId == null || JoutioConstants.SYSTEM_USER_ID.equals(userId);
    }
}
