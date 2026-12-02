package com.joutio.player.infrastructure.out.persistence.entity;

import java.io.Serializable;
import java.util.Objects;

/** Clé composite de {@link PlayerFollowEntity}. */
public class PlayerFollowKey implements Serializable {

    private String followerId;
    private String followedId;

    public PlayerFollowKey() {
    }

    public PlayerFollowKey(String followerId, String followedId) {
        this.followerId = followerId;
        this.followedId = followedId;
    }

    @Override
    public boolean equals(Object other) {
        if (this == other) {
            return true;
        }
        if (!(other instanceof PlayerFollowKey that)) {
            return false;
        }
        return Objects.equals(followerId, that.followerId) && Objects.equals(followedId, that.followedId);
    }

    @Override
    public int hashCode() {
        return Objects.hash(followerId, followedId);
    }
}
