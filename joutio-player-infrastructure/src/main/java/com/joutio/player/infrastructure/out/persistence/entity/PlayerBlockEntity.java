package com.joutio.player.infrastructure.out.persistence.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.IdClass;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.Setter;

import java.time.Instant;

/** Projection JPA d'un blocage actif. */
@Getter
@Setter
@Entity
@Table(name = "player_block")
@IdClass(PlayerBlockKey.class)
public class PlayerBlockEntity {

    @Id
    @Column(name = "blocker_id", length = 255, nullable = false)
    private String blockerId;

    @Id
    @Column(name = "blocked_id", length = 255, nullable = false)
    private String blockedId;

    @Column(name = "blocked_at", nullable = false)
    private Instant blockedAt;
}
