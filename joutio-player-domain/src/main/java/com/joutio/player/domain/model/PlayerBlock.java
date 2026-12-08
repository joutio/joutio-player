package com.joutio.player.domain.model;

import com.joutio.player.domain.event.PlayerBlockEvent;
import java.time.Instant;

/**
 * Le blocage d'un joueur par un autre ({@code PlayerBlockAggregate}), clé {@code bloqueur:bloqué}. Lu par l'un et
 * l'autre : le blocage est symétrique pour les défis, les abonnements et l'appariement.
 *
 * @param blocked   blocage en cours ; faux après un déblocage
 * @param changedAt date du dernier blocage ou du dernier déblocage
 * @param version   séquence du dernier événement appliqué
 */
public record PlayerBlock(String blockId, String blockerId, String blockedId, boolean blocked, Instant changedAt,
                          long version) {

    /** La clé de la ressource {@code player-block}. */
    public static String key(String blockerId, String blockedId) {
        return blockerId + ":" + blockedId;
    }

    /** Le blocage après {@code event}, de séquence {@code version}. */
    public static PlayerBlock of(PlayerBlockEvent event, long version) {
        String key = key(event.blockerId(), event.blockedId());
        return switch (event) {
            case PlayerBlockEvent.PlayerBlockedEvent blocked ->
                    new PlayerBlock(key, event.blockerId(), event.blockedId(), true, blocked.blockedAt(), version);
            case PlayerBlockEvent.PlayerUnblockedEvent unblocked ->
                    new PlayerBlock(key, event.blockerId(), event.blockedId(), false, unblocked.unblockedAt(), version);
        };
    }
}
