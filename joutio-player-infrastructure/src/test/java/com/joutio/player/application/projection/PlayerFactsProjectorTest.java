package com.joutio.player.application.projection;

import com.joutio.identity.domain.event.UserEvent;
import com.joutio.identity.domain.identifier.AccountDeletionIdentifier;
import com.joutio.identity.domain.identifier.UserIdentifier;
import com.joutio.player.application.port.out.PlayerFactsRepositoryPort;
import com.joutio.player.domain.identifier.PlayerIdentifier;
import org.junit.jupiter.api.Test;

import java.time.Instant;

import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;

class PlayerFactsProjectorTest {

    private static final Instant NOW = Instant.parse("2026-12-20T10:00:00Z");
    private static final PlayerIdentifier PLAYER = new PlayerIdentifier("u1");

    private final PlayerFactsRepositoryPort facts = mock(PlayerFactsRepositoryPort.class);
    private final PlayerFactsProjector projector = new PlayerFactsProjector(facts);

    @Test
    void aDeletedAccount_isForgotten() {
        projector.on(new UserEvent.UserAccountDeletedEvent(new UserIdentifier("u1"),
                new AccountDeletionIdentifier("deletion-1"), NOW));

        verify(facts).forget(PLAYER);
    }
}
