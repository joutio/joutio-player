package com.joutio.player.infrastructure.config;

import com.joutio.microservice.core.domain.constant.JoutioConstants;
import com.joutio.player.domain.command.PlayerProfileCommand.CreatePlayerProfileCommand;
import com.joutio.player.domain.identifier.PlayerIdentifier;
import com.joutio.player.infrastructure.properties.AppProperties;
import org.axonframework.commandhandling.gateway.CommandGateway;
import org.junit.jupiter.api.Test;

import java.util.concurrent.CompletableFuture;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.argThat;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

class ProfileDataSeederTest {

    private final CommandGateway commandGateway = mock(CommandGateway.class);

    @Test
    void seedsTheSystemProfile_idempotently() {
        when(commandGateway.send(any())).thenReturn(CompletableFuture.completedFuture(null));

        new ProfileDataSeeder(commandGateway, new AppProperties(new AppProperties.SeedData(true))).run();

        verify(commandGateway).send(argThat((Object command) ->
                command instanceof CreatePlayerProfileCommand create
                        && create.playerId().equals(new PlayerIdentifier(JoutioConstants.SYSTEM_USER_ID))
                        && create.proposedPseudonym().equals(ProfileDataSeeder.SYSTEM_PSEUDONYM)));
    }

    @Test
    void doesNothingWhenDisabled() {
        new ProfileDataSeeder(commandGateway, new AppProperties(new AppProperties.SeedData(false))).run();

        verifyNoInteractions(commandGateway);
    }
}