package com.joutio.player.infrastructure.config;

import com.joutio.microservice.core.domain.constant.JoutioConstants;
import com.joutio.player.domain.command.PlayerProfileCommand.CreatePlayerProfileCommand;
import com.joutio.player.infrastructure.properties.AppProperties;
import org.axonframework.commandhandling.gateway.CommandGateway;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

/**
 * Garantit le profil du compte système (bot), créé par identity au démarrage : si player n'écoutait pas encore,
 * l'inscription lui a échappé. La création est idempotente dans l'agrégat.
 */
@Component
public class ProfileDataSeeder implements CommandLineRunner {

    private static final Logger logger = LoggerFactory.getLogger(ProfileDataSeeder.class);

    private final CommandGateway commandGateway;
    private final boolean enabled;

    public ProfileDataSeeder(CommandGateway commandGateway, AppProperties properties) {
        this.commandGateway = commandGateway;
        this.enabled = properties.seedData().enabled();
    }

    @Override
    public void run(String... args) {
        if (!enabled) {
            return;
        }
        commandGateway.send(CreatePlayerProfileCommand.of(JoutioConstants.SYSTEM_USER_ID,
                        JoutioConstants.SYSTEM_USER_NAME))
                .whenComplete((_, error) -> {
                    if (error != null) {
                        logger.error("System profile not seeded", error);
                    }
                });
    }
}
