package com.joutio.player.domain.model;

import java.time.Instant;

/** Un suivi actif. */
public record PlayerFollow(String followerId, String followedId, Instant followedAt) {
}
