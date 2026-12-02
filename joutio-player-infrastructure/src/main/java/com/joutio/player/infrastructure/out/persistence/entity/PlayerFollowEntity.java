package com.joutio.player.infrastructure.out.persistence.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.IdClass;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.Setter;

import java.time.Instant;

/** Projection JPA d'un suivi actif. */
@Getter
@Setter
@Entity
@Table(name = "player_follow")
@IdClass(PlayerFollowKey.class)
public class PlayerFollowEntity {

    @Id
    @Column(name = "follower_id", length = 255, nullable = false)
    private String followerId;

    @Id
    @Column(name = "followed_id", length = 255, nullable = false)
    private String followedId;

    @Column(name = "followed_at", nullable = false)
    private Instant followedAt;
}
