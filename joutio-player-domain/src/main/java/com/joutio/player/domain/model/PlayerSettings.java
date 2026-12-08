package com.joutio.player.domain.model;

import com.joutio.microservice.core.domain.model.i18n.Language;
import org.jspecify.annotations.Nullable;
import java.time.Instant;
import java.util.List;

/**
 * Les réglages privés d'un joueur : l'état de {@code PlayerSettingsAggregate}, porté entier par chacun de ses
 * événements et servi tel quel ({@code GetProfileSettingsQuery}).
 *
 * @param interests             codes {@code TopicCategory} ordonnés (le premier est l'univers principal), 3 au plus
 * @param autoTrainOnTimeout    entraînement contre le bot quand une recherche expire sans adversaire
 * @param onboardingCompletedAt fin (ou abandon) du parcours d'accueil, {@code null} tant qu'il reste à faire
 * @param version               séquence de l'événement qui porte cet état ; -1 : valeurs par défaut, rien de réglé
 */
public record PlayerSettings(
        String userId,
        Language language,
        List<String> interests,
        boolean autoTrainOnTimeout,
        @Nullable Instant onboardingCompletedAt,
        long version
) {

    public PlayerSettings {
        interests = interests == null ? List.of() : List.copyOf(interests);
    }

    /** Réglages d'un joueur qui n'a encore rien choisi, avant tout événement. */
    public static PlayerSettings defaults(String userId) {
        return new PlayerSettings(userId, ProfileRules.DEFAULT_LANGUAGE, List.of(),
                ProfileRules.DEFAULT_AUTO_TRAIN_ON_TIMEOUT, null, -1);
    }
}
