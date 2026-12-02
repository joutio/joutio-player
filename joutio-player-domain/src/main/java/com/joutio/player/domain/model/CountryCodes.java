package com.joutio.player.domain.model;

import java.util.Locale;
import java.util.Set;

/** Pays du profil : code ISO 3166-1 alpha-2 strict (décision du 2026-11-13, {@code editer-profil.md} § 4). */
public final class CountryCodes {

    /** Codes ISO 3166-1 alpha-2 connus du JDK. */
    public static final Set<String> ISO = Set.of(Locale.getISOCountries());

    private CountryCodes() {
    }

    /** Vrai pour un code ISO alpha-2 en majuscules. */
    public static boolean isValid(String code) {
        return code != null && ISO.contains(code);
    }
}
