package com.joutio.player.infrastructure.out.persistence.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import jakarta.persistence.Version;
import lombok.Getter;
import lombok.Setter;

/** Read model de la popularité ({@code PlayerPopularity}) ; sa version est celle de la ligne. */
@Getter
@Setter
@Entity
@Table(name = "player_popularity")
public class PlayerPopularityJpaEntity {

    @Id
    @Column(name = "user_id", nullable = false)
    private String playerId;

    @Column(name = "followers", nullable = false)
    private int followers;

    @Column(name = "following", nullable = false)
    private int following;

    @Version
    @Column(name = "version", nullable = false)
    private long version;
}
