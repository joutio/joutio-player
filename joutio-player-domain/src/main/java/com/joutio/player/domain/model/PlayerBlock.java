package com.joutio.player.domain.model;

import java.time.Instant;

/** Un blocage actif. */
public record PlayerBlock(String blockerId, String blockedId, Instant blockedAt) {
}
