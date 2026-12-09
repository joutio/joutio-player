package com.joutio.player.domain.model;

import com.joutio.player.domain.exception.PlayerValueProblems;
import com.joutio.player.domain.identifier.PlayerIdentifier;
import org.jmolecules.ddd.types.ValueObject;

import java.nio.charset.StandardCharsets;
import java.util.Locale;
import java.util.SplittableRandom;
import java.util.UUID;
import java.util.regex.Pattern;

/**
 * Le pseudonyme d'un joueur : 3 à 20 caractères, lettres ASCII, chiffres et tiret bas, commençant par une lettre. Unique
 * sans tenir compte de la casse ({@link #key()}).
 */
public record Pseudonym(String value) implements ValueObject {

    public static final int MIN_LENGTH = 3;
    public static final int MAX_LENGTH = 20;

    private static final Pattern PATTERN = Pattern.compile("^[A-Za-z][A-Za-z0-9_]{2,19}$");

    private static final String[] ADJECTIVES = {
            "Swift", "Brave", "Calm", "Bold", "Bright",
            "Cool", "Dark", "Epic", "Fast", "Fierce",
            "Glad", "Grand", "Happy", "Iron", "Jolly",
            "Kind", "Lucky", "Mega", "Noble", "Proud",
            "Quick", "Rare", "Sharp", "Sly", "Smart",
            "Soft", "Stern", "Super", "True", "Wild"
    };

    private static final String[] ANIMALS = {
            "Bear", "Cat", "Crow", "Deer", "Eagle",
            "Falcon", "Fox", "Hawk", "Jaguar", "Lion",
            "Lynx", "Otter", "Owl", "Panda", "Panther",
            "Raven", "Shark", "Tiger", "Wolf", "Zebra"
    };

    public Pseudonym {
        if (!isValid(value)) {
            throw new PlayerValueProblems.PseudonymInvalidProblem(value, MIN_LENGTH, MAX_LENGTH);
        }
    }

    /** Vrai si {@code candidate} est un pseudonyme : la saisie se vérifie sans exception. */
    public static boolean isValid(String candidate) {
        return candidate != null && PATTERN.matcher(candidate).matches();
    }

    /**
     * Le pseudonyme proposé à un joueur qui s'inscrit (ex. {@code SwiftFox42}), <b>déterministe</b> : dérivé de son
     * identifiant et du numéro de tentative (0 pour la première), il est le même à chaque rejeu de l'inscription.
     */
    public static Pseudonym proposedFor(PlayerIdentifier playerId, int attempt) {
        byte[] seed = (playerId.value() + ":" + attempt).getBytes(StandardCharsets.UTF_8);
        SplittableRandom random = new SplittableRandom(UUID.nameUUIDFromBytes(seed).getMostSignificantBits());
        String adjective = ADJECTIVES[random.nextInt(ADJECTIVES.length)];
        String animal = ANIMALS[random.nextInt(ANIMALS.length)];
        int number = 10 + random.nextInt(90);
        return new Pseudonym(adjective + animal + number);
    }

    /** La clé d'unicité, en minuscules. */
    public String key() {
        return value.toLowerCase(Locale.ROOT);
    }
}
