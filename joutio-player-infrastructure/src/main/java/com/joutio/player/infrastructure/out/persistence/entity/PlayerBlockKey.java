package com.joutio.player.infrastructure.out.persistence.entity;

import java.io.Serializable;
import java.util.Objects;

/** Clé composite de {@link PlayerBlockJpaEntity}. */
public class PlayerBlockKey implements Serializable {

    private String blockerId;
    private String blockedId;

    public PlayerBlockKey() {
    }

    public PlayerBlockKey(String blockerId, String blockedId) {
        this.blockerId = blockerId;
        this.blockedId = blockedId;
    }

    @Override
    public boolean equals(Object other) {
        return other instanceof PlayerBlockKey that && Objects.equals(blockerId, that.blockerId) && Objects.equals(blockedId, that.blockedId);
    }

    @Override
    public int hashCode() {
        return Objects.hash(blockerId, blockedId);
    }
}
