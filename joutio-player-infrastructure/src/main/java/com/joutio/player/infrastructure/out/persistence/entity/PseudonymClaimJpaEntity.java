package com.joutio.player.infrastructure.out.persistence.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.Setter;

import java.time.Instant;

/** Réservation unique d'un pseudonyme, par sa clé insensible à la casse. */
@Getter
@Setter
@Entity
@Table(name = "pseudonym_claim")
public class PseudonymClaimJpaEntity {

    @Id
    @Column(name = "pseudonym_key", length = 100, nullable = false)
    private String pseudonymKey;

    @Column(name = "user_id", nullable = false)
    private String playerId;

    @Column(name = "created_at", nullable = false)
    private Instant createdAt;
}
