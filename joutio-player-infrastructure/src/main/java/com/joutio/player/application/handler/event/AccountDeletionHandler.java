package com.joutio.player.application.handler.event;

import com.joutio.player.domain.command.PlayerProfileCommand;
import com.joutio.player.domain.command.PlayerSettingsCommand;
import com.joutio.player.application.service.RelationService;
import com.joutio.axon.autoconfigure.erasure.AxonEventStoreErasureService;
import com.joutio.identity.domain.event.UserEvent.UserAccountDeletedEvent;
import org.axonframework.config.ProcessingGroup;
import org.axonframework.eventhandling.EventHandler;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;

/**
 * Effacement local du profil, de la présence, des suivis et des blocages à la suppression du compte, puis de leurs
 * agrégats dans l'event store. Les joueurs qui le suivaient ou qu'il suivait reçoivent leurs compteurs à jour.
 */
@Component
@ProcessingGroup("account-deletion-player")
public class AccountDeletionHandler {

    private final JdbcTemplate jdbcTemplate;
    private final AxonEventStoreErasureService eventStoreErasureService;
    private final RelationService relations;

    public AccountDeletionHandler(JdbcTemplate jdbcTemplate,
                                  AxonEventStoreErasureService eventStoreErasureService,
                                  RelationService relations) {
        this.jdbcTemplate = jdbcTemplate;
        this.eventStoreErasureService = eventStoreErasureService;
        this.relations = relations;
    }

    @EventHandler
    @Transactional
    public void on(UserAccountDeletedEvent event) {
        String userId = event.userId();
        List<String> aggregateIds = new ArrayList<>(List.of(
                PlayerProfileCommand.profileId(userId), PlayerSettingsCommand.settingsId(userId)));
        aggregateIds.addAll(jdbcTemplate.queryForList("""
                SELECT 'follow:' || follower_id || ':' || followed_id FROM player_follow
                WHERE follower_id = ? OR followed_id = ?
                UNION
                SELECT 'block:' || blocker_id || ':' || blocked_id FROM player_block
                WHERE blocker_id = ? OR blocked_id = ?
                """, String.class, userId, userId, userId, userId));
        List<String> counterparts = jdbcTemplate.queryForList("""
                SELECT followed_id FROM player_follow WHERE follower_id = ?
                UNION
                SELECT follower_id FROM player_follow WHERE followed_id = ?
                """, String.class, userId, userId);
        jdbcTemplate.update("DELETE FROM player_follow WHERE follower_id = ? OR followed_id = ?", userId, userId);
        jdbcTemplate.update("DELETE FROM player_block WHERE blocker_id = ? OR blocked_id = ?", userId, userId);
        jdbcTemplate.update("DELETE FROM presence_session WHERE user_id = ?", userId);
        jdbcTemplate.update("DELETE FROM presence_entry WHERE user_id = ?", userId);
        jdbcTemplate.update("DELETE FROM player_profile WHERE user_id = ?", userId);
        jdbcTemplate.update("DELETE FROM player_settings WHERE user_id = ?", userId);
        jdbcTemplate.update("DELETE FROM pseudonym_claim WHERE user_id = ?", userId);
        // Ressources du joueur, et relations dont il est le lecteur ou la cible (clé lecteur:cible).
        jdbcTemplate.update("DELETE FROM live_version WHERE user_id = ? OR user_id LIKE ? OR user_id LIKE ?",
                userId, userId + ":%", "%:" + userId);
        relations.followCountsChanged(counterparts);
        eventStoreErasureService.eraseAggregates(aggregateIds);
    }
}
