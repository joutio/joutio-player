package com.joutio.player.domain.model;

import com.joutio.player.domain.exception.PlayerValueProblems;
import org.jmolecules.ddd.types.ValueObject;

/** La bio du profil : sans espaces autour, jamais vide (une bio vide s'efface). */
public record PlayerBio(String value) implements ValueObject {

    public static final int MAX_LENGTH = 300;

    public PlayerBio {
        if (value == null || value.isBlank()) {
            throw new PlayerValueProblems.BioEmptyProblem();
        }
        value = value.trim();
        if (value.length() > MAX_LENGTH) {
            throw new PlayerValueProblems.BioTooLongProblem(MAX_LENGTH);
        }
    }
}
