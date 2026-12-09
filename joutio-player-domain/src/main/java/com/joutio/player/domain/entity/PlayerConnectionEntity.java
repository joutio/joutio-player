package com.joutio.player.domain.entity;

import com.joutio.player.domain.aggregate.PlayerPresenceAggregate;
import com.joutio.player.domain.identifier.PlayerConnectionIdentifier;
import org.jmolecules.ddd.types.Entity;

import java.time.Instant;

/** Une connexion du joueur (un appareil, un onglet) : il est en ligne tant qu'il en garde une. */
public class PlayerConnectionEntity implements Entity<PlayerPresenceAggregate, PlayerConnectionIdentifier> {

    private final PlayerConnectionIdentifier id;
    private final Instant connectedAt;

    public PlayerConnectionEntity(PlayerConnectionIdentifier id, Instant connectedAt) {
        this.id = id;
        this.connectedAt = connectedAt;
    }

    @Override
    public PlayerConnectionIdentifier getId() {
        return id;
    }

    public Instant connectedAt() {
        return connectedAt;
    }

    /** Une entité se reconnaît à son identité. */
    @Override
    public boolean equals(Object other) {
        return other instanceof PlayerConnectionEntity entity && id.equals(entity.id);
    }

    @Override
    public int hashCode() {
        return id.hashCode();
    }
}
