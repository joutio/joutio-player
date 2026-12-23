package com.joutio.player.domain.model;

/** Ce qu'un joueur peut faire d'un style d'avatar, jugé par son casier ({@link LockerStyles#stateOf}). */
public enum AvatarStyleState {
    /** Le style se porte : gratuit, débloqué par une récompense ou ouvert par le Premium. */
    AVAILABLE,
    /** Le style se débloque par une récompense (ou le Premium). */
    REWARD_LOCKED,
    /** Le style demande le Premium. */
    PREMIUM_LOCKED
}
