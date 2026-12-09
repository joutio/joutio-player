package com.joutio.player.domain.model;

import com.joutio.player.domain.exception.PlayerValueProblems;
import org.jmolecules.ddd.types.ValueObject;

/** L'adresse de la bannière du profil (image panoramique) : jamais vide (une bannière vide s'efface). */
public record BannerUrl(String value) implements ValueObject {

    public static final int MAX_LENGTH = 1024;

    public BannerUrl {
        if (value == null || value.isBlank()) {
            throw new PlayerValueProblems.BannerUrlEmptyProblem();
        }
        if (value.length() > MAX_LENGTH) {
            throw new PlayerValueProblems.BannerUrlTooLongProblem(MAX_LENGTH);
        }
    }
}
