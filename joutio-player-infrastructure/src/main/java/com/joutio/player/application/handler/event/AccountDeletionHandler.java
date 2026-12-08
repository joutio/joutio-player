package com.joutio.player.application.handler.event;

import com.joutio.player.domain.command.PlayerPopularityCommand;
import com.joutio.player.domain.command.PlayerPopularityCommand.CountFollowedPlayerCommand;
import com.joutio.player.domain.command.PlayerPopularityCommand.CountPlayerFollowerCommand;
import com.joutio.player.domain.command.PlayerProfileCommand;
import com.joutio.player.domain.command.PlayerSettingsCommand;
import com.joutio.axon.autoconfigure.erasure.AxonEventStoreErasureService;
import com.joutio.identity.domain.event.UserEvent.UserAccountDeletedEvent;
import org.axonframework.commandhandling.gateway.CommandGateway;
import org.axonframework.config.ProcessingGroup;
import org.axonframework.eventhandling.EventHandler;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.ArrayList;
import java.util.List;

/**
 * Effacement local du profil, de la présence, des suivis, des blocages et de la popularité à la suppression du
 * compte, puis de leurs agrégats dans l'event store. Les joueurs qui le suivaient ou qu'il suivait ne le comptent
 * plus dans leur popularité.
 */
@Component
@ProcessingGroup("account-deletion-player")
public class AccountDeletionHandler {

    private final JdbcTemplate jdbcTemplate;
    private final AxonEventStoreErasureService eventStoreErasureService;
    private final CommandGateway commands;

    public AccountDeletionHandler(JdbcTemplate jdbcTemplate,
                                  AxonEventStoreErasureService eventStoreErasureService,
                                  CommandGateway commands) {
        this.jdbcTemplate = jdbcTemplate;
        this.eventStoreErasureService = eventStoreErasureService;
        this.commands = commands;
    }

    @EventHandler
    @Transactional
    public void on(UserAccountDeletedEvent event) {
        String userId = event.userId();
        List<String> aggregateIds = new ArrayList<>(List.of(PlayerProfileCommand.profileId(userId),
                PlayerSettingsCommand.settingsId(userId), PlayerPopularityCommand.popularityId(userId)));
        aggregateIds.addAll(jdbcTemplate.queryForList("""
                SELECT 'follow:' || follower_id || ':' || followed_id FROM player_follow
                WHERE follower_id = ? OR followed_id = ?
                UNION
                SELECT 'block:' || blocker_id || ':' || blocked_id FROM player_block
                WHERE blocker_id = ? OR blocked_id = ?
                """, String.class, userId, userId, userId, userId));
        List<String> followed = jdbcTemplate.queryForList(
                "SELECT followed_id FROM player_follow WHERE follower_id = ? AND followed", String.class, userId);
        List<String> followers = jdbcTemplate.queryForList(
                "SELECT follower_id FROM player_follow WHERE followed_id = ? AND followed", String.class, userId);
        jdbcTemplate.update("DELETE FROM player_follow WHERE follower_id = ? OR followed_id = ?", userId, userId);
        jdbcTemplate.update("DELETE FROM player_block WHERE blocker_id = ? OR blocked_id = ?", userId, userId);
        jdbcTemplate.update("DELETE FROM presence_session WHERE user_id = ?", userId);
        jdbcTemplate.update("DELETE FROM presence_entry WHERE user_id = ?", userId);
        jdbcTemplate.update("DELETE FROM player_profile WHERE user_id = ?", userId);
        jdbcTemplate.update("DELETE FROM player_settings WHERE user_id = ?", userId);
        jdbcTemplate.update("DELETE FROM pseudonym_claim WHERE user_id = ?", userId);
        jdbcTemplate.update("DELETE FROM player_popularity WHERE user_id = ?", userId);
        Instant now = Instant.now();
        followed.forEach(other -> commands.send(CountPlayerFollowerCommand.of(other, userId, false, now)));
        followers.forEach(other -> commands.send(CountFollowedPlayerCommand.of(other, userId, false, now)));
        eventStoreErasureService.eraseAggregates(aggregateIds);
    }
}
