package com.joutio.player.application.projection;

import com.joutio.identity.domain.event.UserEvent;
import com.joutio.player.application.port.out.PlayerFactsRepositoryPort;
import com.joutio.player.domain.event.PlayerBlockEvent;
import com.joutio.player.domain.identifier.PlayerIdentifier;
import org.axonframework.config.ProcessingGroup;
import org.axonframework.eventhandling.EventHandler;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

/**
 * La mini-projection côté commande de player ({@code cmd_block}), lue par {@code PlayerBlocksPort}, jamais par un
 * {@code @QueryHandler}. Groupe dédié, rejouable, avec son propre token ;
 * seule source de ses tables. Une ligne par fait, enregistrée par son identifiant : un rejeu redonne le même état.
 */
@Component
@ProcessingGroup("player-command-rights")
public class PlayerFactsProjector {

    private final PlayerFactsRepositoryPort facts;

    public PlayerFactsProjector(PlayerFactsRepositoryPort facts) {
        this.facts = facts;
    }

    @EventHandler
    @Transactional
    public void on(PlayerBlockEvent.PlayerBlockedEvent event) {
        facts.saveBlock(event.blockerId(), event.blockedId());
    }

    @EventHandler
    @Transactional
    public void on(PlayerBlockEvent.PlayerUnblockedEvent event) {
        facts.deleteBlock(event.blockerId(), event.blockedId());
    }

    @EventHandler
    @Transactional
    public void on(UserEvent.UserAccountDeletedEvent event) {
        facts.forget(playerOf(event.userId()));
    }

    private static PlayerIdentifier playerOf(com.joutio.identity.domain.identifier.UserIdentifier userId) {
        return new PlayerIdentifier(userId.value());
    }
}
