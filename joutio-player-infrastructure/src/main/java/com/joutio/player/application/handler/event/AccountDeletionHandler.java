package com.joutio.player.application.handler.event;

import com.joutio.axon.autoconfigure.erasure.AxonEventStoreErasureService;
import com.joutio.identity.domain.event.UserEvent.UserAccountDeletedEvent;
import com.joutio.player.application.port.out.PlayerPopularityRepositoryPort;
import com.joutio.player.application.port.out.PlayerLockerRepositoryPort;
import com.joutio.player.application.port.out.PlayerPresenceRepositoryPort;
import com.joutio.player.application.port.out.ProfileRepositoryPort;
import com.joutio.player.application.port.out.PseudonymClaimPort;
import com.joutio.player.application.port.out.RelationRepositoryPort;
import com.joutio.player.application.service.PlayerPopularityService;
import com.joutio.player.domain.identifier.PlayerBlockIdentifier;
import com.joutio.player.domain.identifier.PlayerFollowIdentifier;
import com.joutio.player.domain.identifier.PlayerIdentifier;
import com.joutio.player.domain.identifier.PlayerLockerIdentifier;
import com.joutio.player.domain.identifier.PlayerPresenceIdentifier;
import com.joutio.player.domain.identifier.PlayerProfileIdentifier;
import com.joutio.player.domain.identifier.PlayerSettingsIdentifier;
import com.joutio.player.domain.identifier.PlayerTopicFollowIdentifier;
import com.joutio.player.domain.query.PlayerBlock;
import com.joutio.player.domain.query.PlayerFollow;
import com.joutio.player.domain.query.PlayerTopicFollow;
import org.axonframework.config.ProcessingGroup;
import org.axonframework.eventhandling.EventHandler;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;

/**
 * Effacement du joueur à la suppression de son compte : profil, réglages, présence, casier, suivis, blocages, popularité et
 * pseudonyme, puis ses agrégats dans l'event store. Les joueurs qu'il suivait ou qui le suivaient ne le comptent plus.
 */
@Component
@ProcessingGroup("account-deletion-player")
public class AccountDeletionHandler {

    private final ProfileRepositoryPort profiles;
    private final RelationRepositoryPort relations;
    private final PlayerPresenceRepositoryPort presences;
    private final PlayerLockerRepositoryPort lockers;
    private final PlayerPopularityRepositoryPort popularities;
    private final PseudonymClaimPort claims;
    private final PlayerPopularityService popularity;
    private final AxonEventStoreErasureService eventStore;

    public AccountDeletionHandler(ProfileRepositoryPort profiles,
                                  RelationRepositoryPort relations,
                                  PlayerPresenceRepositoryPort presences,
                                  PlayerLockerRepositoryPort lockers,
                                  PlayerPopularityRepositoryPort popularities,
                                  PseudonymClaimPort claims,
                                  PlayerPopularityService popularity,
                                  AxonEventStoreErasureService eventStore) {
        this.profiles = profiles;
        this.relations = relations;
        this.presences = presences;
        this.lockers = lockers;
        this.popularities = popularities;
        this.claims = claims;
        this.popularity = popularity;
        this.eventStore = eventStore;
    }

    @EventHandler
    @Transactional
    public void on(UserAccountDeletedEvent event) {
        PlayerIdentifier playerId = new PlayerIdentifier(event.userId().value());
        List<PlayerFollow> follows = relations.findFollowsInvolving(playerId);
        List<PlayerBlock> blocks = relations.findBlocksInvolving(playerId);
        List<PlayerTopicFollow> topicFollows = relations.findTopicFollowsOf(playerId);

        List<String> aggregateIds = new ArrayList<>();
        aggregateIds.add(PlayerProfileIdentifier.of(playerId).value());
        aggregateIds.add(PlayerSettingsIdentifier.of(playerId).value());
        aggregateIds.add(PlayerPresenceIdentifier.of(playerId).value());
        aggregateIds.add(PlayerLockerIdentifier.of(playerId).value());
        follows.forEach(follow ->
                aggregateIds.add(PlayerFollowIdentifier.between(follow.followerId(), follow.followedId()).value()));
        blocks.forEach(block ->
                aggregateIds.add(PlayerBlockIdentifier.between(block.blockerId(), block.blockedId()).value()));
        topicFollows.forEach(follow ->
                aggregateIds.add(PlayerTopicFollowIdentifier.between(follow.playerId(), follow.topicId()).value()));

        follows.stream()
                .filter(PlayerFollow::followed)
                .forEach(follow -> forget(playerId, follow, event));

        relations.deleteInvolving(playerId);
        profiles.delete(playerId);
        presences.delete(playerId);
        lockers.delete(playerId);
        popularities.delete(playerId);
        claims.releaseAll(playerId);
        eventStore.eraseAggregates(aggregateIds);
    }

    /** L'autre joueur du suivi ne compte plus le joueur supprimé. */
    private void forget(PlayerIdentifier deleted, PlayerFollow follow, UserAccountDeletedEvent event) {
        if (follow.followerId().equals(deleted)) {
            popularity.followerLost(follow.followedId());
        } else {
            popularity.followingLost(follow.followerId());
        }
    }
}
