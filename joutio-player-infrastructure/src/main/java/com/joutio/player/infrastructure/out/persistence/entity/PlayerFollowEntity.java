package com.joutio.player.infrastructure.out.persistence.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.IdClass;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.Setter;

import java.time.Instant;

/** Read model d'un suivi ({@code PlayerFollow}), gardé après « ne plus suivre ». */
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

    @Column(name = "followed", nullable = false)
    private boolean followed;

    @Column(name = "changed_at", nullable = false)
    private Instant changedAt;

    @Column(name = "version", nullable = false)
    private long version;
}
