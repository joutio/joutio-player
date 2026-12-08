package com.joutio.player.infrastructure.out.persistence.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

import java.time.Instant;

/**
 * Entité JPA de la présence joueur (read-model éphémère, mis à jour par le cycle de vie des
 * sessions temps réel). {@code offlineDeadlineAt} arme l'échéance de passage hors ligne
 * confirmée par le balayeur périodique ; {@code gameId} suit les parties de game.
 */
@Getter
@Setter
@Entity
@Table(name = "presence_entry", indexes = {
        @Index(name = "idx_presence_entry_last_seen", columnList = "last_seen_at"),
        @Index(name = "idx_presence_entry_offline_deadline", columnList = "offline_deadline_at")
})
public class PresenceEntity {

    @Id
    @Column(name = "user_id", nullable = false)
    private String userId;

    @Column(name = "online", nullable = false)
    private boolean online;

    /** Partie en cours, {@code null} hors partie. */
    @Column(name = "game_id")
    private String gameId;

    @Column(name = "last_seen_at")
    private Instant lastSeenAt;

    @Column(name = "offline_deadline_at")
    private Instant offlineDeadlineAt;

    /** Changements de statut : écrit seulement par {@code nextVersion}, jamais par un {@code save}. */
    @Column(name = "version", nullable = false, updatable = false)
    private long version;
}
