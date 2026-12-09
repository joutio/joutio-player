package com.joutio.player.domain.model;

import com.joutio.microservice.core.domain.model.i18n.Language;

/** Les réglages d'un joueur qui n'a encore rien réglé. */
public final class PlayerSettingsRules {

    public static final Language DEFAULT_LANGUAGE = Language.FR;

    /** Entraînement automatique contre le bot si aucun adversaire n'est trouvé. */
    public static final boolean DEFAULT_AUTO_TRAIN_ON_TIMEOUT = true;

    private PlayerSettingsRules() {
    }
}
