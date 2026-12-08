package com.joutio.player.application.handler.event;

import com.joutio.player.domain.command.PlayerPopularityCommand.CountFollowedPlayerCommand;
import com.joutio.player.domain.command.PlayerPopularityCommand.CountPlayerFollowerCommand;
import com.joutio.player.domain.event.PlayerFollowEvent;
import org.axonframework.commandhandling.gateway.CommandGateway;
import org.axonframework.config.ProcessingGroup;
import org.axonframework.eventhandling.DisallowReplay;
import org.axonframework.eventhandling.EventHandler;
import org.springframework.stereotype.Component;

/**
 * Compte les suivis dans la popularité des deux joueurs ({@code PlayerPopularityAggregate}) : un abonné pour le
 * suivi, un abonnement pour le suiveur. Les commandes nomment leur source : l'agrégat ne compte rien deux fois.
 */
@Component
@DisallowReplay
@ProcessingGroup("player-popularity-policy")
public class PlayerPopularityPolicy {

    private final CommandGateway commands;

    public PlayerPopularityPolicy(CommandGateway commands) {
        this.commands = commands;
    }

    @EventHandler
    public void on(PlayerFollowEvent.PlayerFollowedEvent event) {
        count(event, true, event.followedAt());
    }

    @EventHandler
    public void on(PlayerFollowEvent.PlayerUnfollowedEvent event) {
        count(event, false, event.unfollowedAt());
    }

    private void count(PlayerFollowEvent event, boolean counted, java.time.Instant at) {
        commands.send(CountPlayerFollowerCommand.of(event.followedId(), event.followerId(), counted, at));
        commands.send(CountFollowedPlayerCommand.of(event.followerId(), event.followedId(), counted, at));
    }
}
