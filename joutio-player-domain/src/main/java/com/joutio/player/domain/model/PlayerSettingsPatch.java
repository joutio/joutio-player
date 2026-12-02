package com.joutio.player.domain.model;

import com.joutio.microservice.core.domain.model.i18n.Language;
import org.jspecify.annotations.Nullable;

import java.util.List;

/** Correctif des réglages : un champ {@code null} reste inchangé ; une liste vide efface les centres d'intérêt. */
public record PlayerSettingsPatch(
        @Nullable Language language,
        @Nullable List<String> interests,
        @Nullable Boolean autoTrainOnTimeout
) {

    public static PlayerSettingsPatch language(Language language) {
        return new PlayerSettingsPatch(language, null, null);
    }

    public static PlayerSettingsPatch interests(List<String> interests) {
        return new PlayerSettingsPatch(null, interests == null ? List.of() : interests, null);
    }

    public static PlayerSettingsPatch autoTrainOnTimeout(boolean autoTrainOnTimeout) {
        return new PlayerSettingsPatch(null, null, autoTrainOnTimeout);
    }
}
