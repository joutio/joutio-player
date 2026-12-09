package com.joutio.player.infrastructure.out.persistence.entity;

import com.joutio.microservice.core.domain.model.search.FieldType;
import com.joutio.microservice.core.domain.model.search.Searchable;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.IdClass;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.Setter;

import java.time.Instant;

/** Read model d'un suivi ({@code PlayerFollow}), gardé après « ne plus suivre » ; catalogue des abonnés et abonnements. */
@Getter
@Setter
@Entity
@Table(name = "player_follow")
@IdClass(PlayerFollowKey.class)
public class PlayerFollowJpaEntity {

    @Id
    @Searchable(type = FieldType.STRING)
    @Column(name = "follower_id", nullable = false)
    private String followerId;

    @Id
    @Searchable(type = FieldType.STRING)
    @Column(name = "followed_id", nullable = false)
    private String followedId;

    @Searchable(type = FieldType.BOOLEAN)
    @Column(name = "followed", nullable = false)
    private boolean followed;

    @Searchable(type = FieldType.DATE)
    @Column(name = "changed_at", nullable = false)
    private Instant changedAt;

    @Column(name = "version", nullable = false)
    private long version;
}
