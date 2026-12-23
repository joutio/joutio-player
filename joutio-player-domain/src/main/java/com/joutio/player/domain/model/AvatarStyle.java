package com.joutio.player.domain.model;

/**
 * Le style DiceBear d'un avatar, et l'accès qu'il demande : {@code BASE} est gratuit, {@code MICAH} se débloque par
 * une récompense de progression ou le Premium, {@code LORELEI} et {@code NOTIONISTS} demandent le Premium. Le casier
 * juge cet accès ({@link LockerStyles}).
 */
public enum AvatarStyle {
    BASE(Access.FREE),
    MICAH(Access.REWARD_OR_PREMIUM),
    LORELEI(Access.PREMIUM),
    NOTIONISTS(Access.PREMIUM);

    /** Ce qu'un style demande pour être porté. */
    public enum Access {
        FREE,
        REWARD_OR_PREMIUM,
        PREMIUM
    }

    private final Access access;

    AvatarStyle(Access access) {
        this.access = access;
    }

    public Access access() {
        return access;
    }
}
