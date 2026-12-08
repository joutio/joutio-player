package com.joutio.player.domain.event;

import com.joutio.player.domain.model.PlayerSettings;

import java.time.Instant;

/** Les réglages privés d'un joueur : l'événement porte les réglages entiers après le changement. */
public sealed interface PlayerSettingsEvent {

    String userId();

    PlayerSettings settings();

    record PlayerSettingsChangedEvent(String userId, PlayerSettings settings, Instant changedAt)
            implements PlayerSettingsEvent {
    }
}
