package com.joutio.player.infrastructure.out.persistence.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.IdClass;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.Setter;

import java.time.Instant;

/** Read model du suivi d'un sujet ({@code PlayerTopicFollow}), gardé après « ne plus suivre ». */
@Getter
@Setter
@Entity
@Table(name = "player_topic_follow")
@IdClass(PlayerTopicFollowKey.class)
public class PlayerTopicFollowJpaEntity {

    @Id
    @Column(name = "user_id", nullable = false)
    private String playerId;

    @Id
    @Column(name = "topic_id", nullable = false)
    private String topicId;

    @Column(name = "followed", nullable = false)
    private boolean followed;

    @Column(name = "changed_at", nullable = false)
    private Instant changedAt;

    @Column(name = "version", nullable = false)
    private long version;
}
