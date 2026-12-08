package com.joutio.player.domain.event;

import com.joutio.player.domain.model.PlayerProfile;

import java.time.Instant;

/** Le profil public d'un joueur : chaque événement porte le profil entier après le changement. */
public sealed interface PlayerProfileEvent {

    String userId();

    PlayerProfile profile();

    record PlayerProfileCreatedEvent(String userId, PlayerProfile profile, Instant createdAt)
            implements PlayerProfileEvent {
    }

    record PlayerProfileChangedEvent(String userId, PlayerProfile profile, Instant changedAt)
            implements PlayerProfileEvent {
    }
}
