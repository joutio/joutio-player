package com.joutio.player.domain.model;

import com.joutio.player.domain.exception.PlayerValueProblems;
import org.jmolecules.ddd.types.ValueObject;

/** Les options de l'avatar DiceBear du joueur, sérialisées en JSON ; jamais vides (sans options : avatar par défaut). */
public record AvatarOptions(String value) implements ValueObject {

    public static final int MAX_LENGTH = 2000;

    public AvatarOptions {
        if (value == null || value.isBlank()) {
            throw new PlayerValueProblems.AvatarOptionsEmptyProblem();
        }
        if (value.length() > MAX_LENGTH) {
            throw new PlayerValueProblems.AvatarOptionsTooLongProblem(MAX_LENGTH);
        }
    }
}
