package com.joutio.player.infrastructure.config;

import com.joutio.player.domain.command.PlayerProfileCommand.CreatePlayerProfileCommand;
import com.joutio.player.domain.identifier.PlayerIdentifier;
import com.joutio.player.domain.model.Pseudonym;
import com.joutio.player.infrastructure.properties.AppProperties;
import com.joutio.microservice.core.domain.constant.JoutioConstants;
import org.axonframework.commandhandling.gateway.CommandGateway;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

import java.time.Instant;

/**
 * Garantit le profil du compte système (bot), créé par identity au démarrage : si player n'écoutait pas encore,
 * l'inscription lui a échappé. La création est idempotente.
 */
@Component
public class ProfileDataSeeder implements CommandLineRunner {

    private static final Logger logger = LoggerFactory.getLogger(ProfileDataSeeder.class);

    /** Le pseudonyme du compte système, l'adversaire des entraînements. */
    static final Pseudonym SYSTEM_PSEUDONYM = new Pseudonym("JoutioBot");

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
        PlayerIdentifier system = new PlayerIdentifier(JoutioConstants.SYSTEM_USER_ID);
        commandGateway.send(CreatePlayerProfileCommand.of(system, SYSTEM_PSEUDONYM, Instant.now()))
                .whenComplete((_, error) -> {
                    if (error != null) {
                        logger.error("System profile not seeded", error);
                    }
                });
    }
}
