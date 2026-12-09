package com.joutio.player.infrastructure.out.persistence.entity;

import java.io.Serializable;
import java.util.Objects;

/** Clé composite de {@link PlayerFollowJpaEntity}. */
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
        return other instanceof PlayerFollowKey that && Objects.equals(followerId, that.followerId) && Objects.equals(followedId, that.followedId);
    }

    @Override
    public int hashCode() {
        return Objects.hash(followerId, followedId);
    }
}
