package com.joutio.player.infrastructure.out.persistence.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.Setter;

/** Read model de la popularité d'un joueur ({@code PlayerPopularity}). */
@Getter
@Setter
@Entity
@Table(name = "player_popularity")
public class PlayerPopularityEntity {

    @Id
    @Column(name = "user_id", length = 255, nullable = false)
    private String userId;

    @Column(name = "followers", nullable = false)
    private int followers;

    @Column(name = "following", nullable = false)
    private int following;

    @Column(name = "version", nullable = false)
    private long version;
}
