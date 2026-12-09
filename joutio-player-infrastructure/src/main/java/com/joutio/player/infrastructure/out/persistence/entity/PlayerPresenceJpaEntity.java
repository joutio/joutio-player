package com.joutio.player.infrastructure.out.persistence.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.Setter;

import java.time.Instant;

/** Read model de la présence ({@code PlayerPresence}) et de la partie en cours, qui sert à retrouver les joueurs d'une partie annulée. */
@Getter
@Setter
@Entity
@Table(name = "player_presence")
public class PlayerPresenceJpaEntity {

    @Id
    @Column(name = "user_id", nullable = false)
    private String playerId;

    @Column(name = "status", length = 16, nullable = false)
    private String status;

    @Column(name = "last_seen_at")
    private Instant lastSeenAt;

    /** Partie en cours, {@code null} hors partie ; jamais servie. */
    @Column(name = "game_id")
    private String gameId;

    @Column(name = "version", nullable = false)
    private long version;
}
