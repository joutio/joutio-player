package com.joutio.player.domain.model;

import com.joutio.player.domain.exception.PlayerValueProblems;
import org.jmolecules.ddd.types.ValueObject;

import java.util.Locale;
import java.util.Set;

/** Le pays du profil : un code ISO 3166-1 alpha-2, reçu en toute casse et gardé en majuscules. */
public record CountryCode(String value) implements ValueObject {

    private static final Set<String> ISO_CODES = Set.of(Locale.getISOCountries());

    public CountryCode {
        if (value == null) {
            throw new PlayerValueProblems.InvalidCountryProblem(null);
        }
        String code = value.trim().toUpperCase(Locale.ROOT);
        if (!ISO_CODES.contains(code)) {
            throw new PlayerValueProblems.InvalidCountryProblem(value);
        }
        value = code;
    }
}
