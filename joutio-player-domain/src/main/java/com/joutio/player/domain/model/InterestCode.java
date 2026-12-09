package com.joutio.player.domain.model;

import com.joutio.player.domain.exception.PlayerValueProblems;
import org.jmolecules.ddd.types.ValueObject;

import java.util.Locale;
import java.util.regex.Pattern;

/**
 * Un centre d'intérêt : le code d'un univers ({@code FOOD_AND_DRINK}…), reçu en toute casse et gardé en majuscules.
 * Player n'en vérifie que la forme ; l'appartenance à {@code TopicCategory} est vérifiée par le BFF.
 */
public record InterestCode(String value) implements ValueObject {

    public static final int MAX_LENGTH = 32;

    private static final Pattern PATTERN = Pattern.compile("^[A-Z][A-Z_]*$");

    public InterestCode {
        if (value == null) {
            throw new PlayerValueProblems.InvalidInterestsProblem("Interest code must be an uppercase category code");
        }
        value = value.trim().toUpperCase(Locale.ROOT);
        if (value.length() > MAX_LENGTH || !PATTERN.matcher(value).matches()) {
            throw new PlayerValueProblems.InvalidInterestsProblem("Interest code must be an uppercase category code");
        }
    }
}
