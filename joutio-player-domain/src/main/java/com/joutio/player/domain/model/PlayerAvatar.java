package com.joutio.player.domain.model;

import org.jmolecules.ddd.types.ValueObject;

/** L'avatar d'un joueur : un style DiceBear et ses attributs. Sans avatar, le profil montre les initiales. */
public record PlayerAvatar(AvatarStyle style, AvatarTraits traits) implements ValueObject {
}
