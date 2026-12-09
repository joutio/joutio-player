package com.joutio.player.infrastructure.out.persistence.entity;

import java.io.Serializable;
import java.util.Objects;

/** Clé composite de {@link PlayerTopicFollowJpaEntity}. */
public class PlayerTopicFollowKey implements Serializable {

    private String playerId;
    private String topicId;

    public PlayerTopicFollowKey() {
    }

    public PlayerTopicFollowKey(String playerId, String topicId) {
        this.playerId = playerId;
        this.topicId = topicId;
    }

    @Override
    public boolean equals(Object other) {
        return other instanceof PlayerTopicFollowKey that && Objects.equals(playerId, that.playerId) && Objects.equals(topicId, that.topicId);
    }

    @Override
    public int hashCode() {
        return Objects.hash(playerId, topicId);
    }
}
