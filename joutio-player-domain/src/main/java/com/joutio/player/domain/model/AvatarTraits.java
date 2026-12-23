package com.joutio.player.domain.model;

import com.joutio.player.domain.exception.PlayerValueProblems;
import org.jmolecules.ddd.types.ValueObject;

import java.util.Map;
import java.util.regex.Pattern;

/**
 * Les attributs DiceBear d'un avatar ({@code hair} → {@code full}, {@code hairColor} → {@code #e6a57e}) : player n'en
 * vérifie que la forme, le catalogue des variantes de chaque style est celui des clients. Vide : les réglages par
 * défaut du style.
 */
public record AvatarTraits(Map<String, String> values) implements ValueObject {

    public static final int MAX_TRAITS = 32;
    private static final Pattern NAME = Pattern.compile("^[a-z][A-Za-z0-9]{0,31}$");
    private static final Pattern VALUE = Pattern.compile("^#?[A-Za-z0-9_]{1,32}$");

    public AvatarTraits {
        if (values == null || values.size() > MAX_TRAITS) {
            throw new PlayerValueProblems.AvatarTraitsInvalidProblem("At most " + MAX_TRAITS + " avatar traits");
        }
        values.forEach((name, value) -> {
            if (name == null || !NAME.matcher(name).matches()) {
                throw new PlayerValueProblems.AvatarTraitsInvalidProblem("Invalid avatar trait name: " + name);
            }
            if (value == null || !VALUE.matcher(value).matches()) {
                throw new PlayerValueProblems.AvatarTraitsInvalidProblem("Invalid value for avatar trait " + name);
            }
        });
        values = Map.copyOf(values);
    }

    public static AvatarTraits none() {
        return new AvatarTraits(Map.of());
    }
}
