package com.joutio.player.application.handler.query;

import com.joutio.player.application.port.out.PlayerPresenceRepositoryPort;
import com.joutio.player.domain.identifier.PlayerIdentifier;
import com.joutio.player.domain.model.PlayerPresenceStatus;
import com.joutio.player.domain.query.PlayerPresence;
import com.joutio.player.domain.query.PlayerPresenceQuery;
import org.junit.jupiter.api.Test;

import java.time.Instant;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

class PlayerPresenceQueryHandlerTest {

    private static final PlayerIdentifier SEEN = new PlayerIdentifier("u1");
    private static final PlayerIdentifier NEVER = new PlayerIdentifier("u2");

    private final PlayerPresenceRepositoryPort presences = mock(PlayerPresenceRepositoryPort.class);
    private final PlayerPresenceQueryHandler handler = new PlayerPresenceQueryHandler(presences);

    @Test
    void presences_comeInTheAskedOrder_offlineForAPlayerNeverSeen() {
        PlayerPresence online = new PlayerPresence(SEEN, PlayerPresenceStatus.ONLINE,
                Instant.parse("2026-12-22T10:00:00Z"), 3);
        when(presences.findAll(List.of(NEVER, SEEN))).thenReturn(List.of(online));

        List<PlayerPresence> served = handler.handle(new PlayerPresenceQuery.GetPresencesQuery(List.of(NEVER, SEEN)));

        assertThat(served).containsExactly(PlayerPresence.offline(NEVER), online);
    }
}
