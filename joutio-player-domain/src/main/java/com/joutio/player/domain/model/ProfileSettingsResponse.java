package com.joutio.player.domain.model;

import com.joutio.microservice.core.domain.model.i18n.Language;

import java.util.List;

/**
 * Les réglages privés d'un joueur en ressource ({@link com.joutio.player.domain.query.ProfileQuery.GetProfileSettingsQuery},
 * lue par lui seul). Émis entiers à chaque changement ; un joueur qui n'a rien
 * réglé lit les valeurs par défaut à la version 0.
 *
 * @param onboardingCompleted le joueur a terminé (ou passé) l'onboarding
 * @param version             nombre d'événements de {@code PlayerSettingsAggregate} appliqués (0 : valeurs par défaut)
 */
public record ProfileSettingsResponse(
        String userId,
        Language language,
        List<String> interests,
        boolean autoTrainOnTimeout,
        boolean onboardingCompleted,
        long version
) {

    public static ProfileSettingsResponse of(String userId, PlayerSettings settings, long version) {
        return new ProfileSettingsResponse(userId, settings.language(), settings.interests(),
                settings.autoTrainOnTimeout(), settings.onboardingCompletedAt() != null, version);
    }

    public static ProfileSettingsResponse defaults(String userId) {
        return of(userId, PlayerSettings.defaults(), 0);
    }
}
