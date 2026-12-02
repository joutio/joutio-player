package com.joutio.player.application.handler.event;

import com.joutio.game.domain.event.GameEvent;
import com.joutio.microservice.core.domain.constant.JoutioConstants;
import com.joutio.player.domain.command.PlayerSettingsCommand.CompleteOnboardingCommand;
import org.axonframework.commandhandling.gateway.CommandGateway;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;

import java.time.Instant;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;

class OnboardingCompletionHandlerTest {

    private final CommandGateway commandGateway = mock(CommandGateway.class);
    private final OnboardingCompletionHandler handler = new OnboardingCompletionHandler(commandGateway);

    private static GameEvent.GameEndedEvent ended(String player1, String player2) {
        return new GameEvent.GameEndedEvent("g1", player1, player1, "A", player2, "B", "t1", 10, 5, 1, 1, 1, 0, 0, 0,
                Instant.now());
    }

    @Test
    void a_human_game_completes_the_onboarding_of_both_players() {
        handler.on(ended("u1", "u2"));

        ArgumentCaptor<CompleteOnboardingCommand> commands =
                ArgumentCaptor.forClass(CompleteOnboardingCommand.class);
        verify(commandGateway, times(2)).send(commands.capture());
        assertThat(commands.getAllValues()).extracting(CompleteOnboardingCommand::userId)
                .containsExactly("u1", "u2");
    }

    @Test
    void a_training_against_the_bot_does_not_count() {
        handler.on(ended("u1", JoutioConstants.SYSTEM_USER_ID));

        verify(commandGateway, never()).send(any(Object.class));
    }
}
