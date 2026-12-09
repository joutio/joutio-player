package com.joutio.player.domain.query;

import org.jmolecules.architecture.cqrs.QueryModel;

/** Nombre de bannières de profil qui utilisent une URL d'image (console média du BFF). */
@QueryModel
public record ImageReferenceCount(String imageUrl, long count) {
}
