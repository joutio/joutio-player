package com.joutio.player.domain.query;

import com.joutio.player.domain.event.PlayerBlockEvent;
import com.joutio.player.domain.identifier.PlayerIdentifier;
import org.jmolecules.architecture.cqrs.QueryModel;

import java.time.Instant;

/**
 * Le blocage d'un joueur par un autre ({@code GetPlayerBlockQuery}), gardé après un déblocage. Lu par l'un et
 * l'autre : le blocage est symétrique pour les défis, les abonnements et l'appariement.
 *
 * @param blocked   blocage en cours ; faux après un déblocage
 * @param changedAt date du dernier blocage ou du dernier déblocage
 * @param version   séquence du dernier fait appliqué
 */
@QueryModel
public record PlayerBlock(
        PlayerIdentifier blockerId,
        PlayerIdentifier blockedId,
        boolean blocked,
        Instant changedAt,
        long version
) {

    /** Le blocage après {@code event}, de séquence {@code sequence}. */
    public static PlayerBlock of(PlayerBlockEvent event, long sequence) {
        return switch (event) {
            case PlayerBlockEvent.PlayerBlockedEvent blocked ->
                    new PlayerBlock(event.blockerId(), event.blockedId(), true, blocked.blockedAt(), sequence);
            case PlayerBlockEvent.PlayerUnblockedEvent unblocked ->
                    new PlayerBlock(event.blockerId(), event.blockedId(), false, unblocked.unblockedAt(), sequence);
        };
    }
}
