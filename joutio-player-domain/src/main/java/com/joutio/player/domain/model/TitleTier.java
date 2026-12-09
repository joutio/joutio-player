package com.joutio.player.domain.model;

import com.joutio.player.domain.exception.PlayerValueProblems;
import org.jmolecules.ddd.types.ValueObject;

import java.util.regex.Pattern;

/**
 * Un palier de maîtrise ({@code OR}, {@code PLATINE}…) : player n'en vérifie que la forme, les paliers sont ceux de
 * progression, dont il ne dépend pas.
 */
public record TitleTier(String value) implements ValueObject {

    private static final Pattern PATTERN = Pattern.compile("^[A-Z][A-Z_]{0,31}$");

    public TitleTier {
        if (value == null || !PATTERN.matcher(value).matches()) {
            throw new PlayerValueProblems.EquippedTitleInvalidProblem(value);
        }
    }
}
