package com.joutio.player.application.handler.event;

import com.joutio.axon.autoconfigure.erasure.AxonEventStoreErasureService;
import com.joutio.identity.domain.event.UserEvent.UserAccountDeletedEvent;
import com.joutio.identity.domain.identifier.AccountDeletionIdentifier;
import com.joutio.identity.domain.identifier.UserIdentifier;
import com.joutio.player.application.port.out.PlayerLockerRepositoryPort;
import com.joutio.player.application.port.out.PlayerPopularityRepositoryPort;
import com.joutio.player.application.port.out.PlayerPresenceRepositoryPort;
import com.joutio.player.application.port.out.ProfileRepositoryPort;
import com.joutio.player.application.port.out.PseudonymClaimPort;
import com.joutio.player.application.port.out.RelationRepositoryPort;
import com.joutio.player.application.service.PlayerPopularityService;
import com.joutio.player.domain.identifier.PlayerIdentifier;
import com.joutio.player.domain.query.PlayerFollow;
import org.junit.jupiter.api.Test;

import java.time.Instant;
import java.util.List;

import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class AccountDeletionHandlerTest {

    private static final Instant NOW = Instant.parse("2026-12-09T10:00:00Z");
    private static final PlayerIdentifier PLAYER = new PlayerIdentifier("player-1");
    private static final PlayerIdentifier FRIEND = new PlayerIdentifier("player-2");
    private static final PlayerIdentifier FAN = new PlayerIdentifier("player-3");

    private final ProfileRepositoryPort profiles = mock(ProfileRepositoryPort.class);
    private final RelationRepositoryPort relations = mock(RelationRepositoryPort.class);
    private final PlayerPresenceRepositoryPort presences = mock(PlayerPresenceRepositoryPort.class);
    private final PlayerLockerRepositoryPort lockers = mock(PlayerLockerRepositoryPort.class);
    private final PlayerPopularityRepositoryPort popularities = mock(PlayerPopularityRepositoryPort.class);
    private final PseudonymClaimPort claims = mock(PseudonymClaimPort.class);
    private final PlayerPopularityService popularity = mock(PlayerPopularityService.class);
    private final AxonEventStoreErasureService eventStore = mock(AxonEventStoreErasureService.class);
    private final AccountDeletionHandler handler = new AccountDeletionHandler(profiles, relations, presences,
            lockers, popularities, claims, popularity, eventStore);

    @Test
    void erasesThePlayer_andTheOthersStopCountingHim() {
        when(relations.findFollowsInvolving(PLAYER)).thenReturn(List.of(
                new PlayerFollow(PLAYER, FRIEND, true, NOW, 0),
                new PlayerFollow(FAN, PLAYER, true, NOW, 0),
                new PlayerFollow(PLAYER, FAN, false, NOW, 1)));

        handler.on(new UserAccountDeletedEvent(new UserIdentifier(PLAYER.value()),
                new AccountDeletionIdentifier("deletion-1"), NOW));

        verify(popularity).followerLost(FRIEND);
        verify(popularity).followingLost(FAN);
        verify(relations).deleteInvolving(PLAYER);
        verify(profiles).delete(PLAYER);
        verify(presences).delete(PLAYER);
        verify(lockers).delete(PLAYER);
        verify(popularities).delete(PLAYER);
        verify(claims).releaseAll(PLAYER);
        verify(eventStore).eraseAggregates(List.of(
                "profile:player-1",
                "settings:player-1",
                "presence:player-1",
                "locker:player-1",
                "follow:player-1:player-2",
                "follow:player-3:player-1",
                "follow:player-1:player-3"));
    }
}
