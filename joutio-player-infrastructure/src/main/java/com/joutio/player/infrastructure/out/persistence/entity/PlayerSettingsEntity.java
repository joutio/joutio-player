package com.joutio.player.infrastructure.out.persistence.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.Setter;

import java.time.Instant;

/** Read model des réglages privés ({@code PlayerSettings}). */
@Getter
@Setter
@Entity
@Table(name = "player_settings")
public class PlayerSettingsEntity {

    @Id
    @Column(name = "user_id", length = 255, nullable = false)
    private String userId;

    /** Code ISO 639-1. */
    @Column(name = "language", length = 5, nullable = false)
    private String language;

    /** Codes {@code TopicCategory} séparés par des virgules, dans l'ordre ; vide : aucun. */
    @Column(name = "interests", length = 255, nullable = false)
    private String interests;

    @Column(name = "auto_train_on_timeout", nullable = false)
    private boolean autoTrainOnTimeout;

    @Column(name = "onboarding_completed_at")
    private Instant onboardingCompletedAt;

    @Column(name = "version", nullable = false)
    private long version;
}
