package com.joutio.player.domain.model;

import com.joutio.player.domain.exception.PlayerValueProblems;
import org.jmolecules.ddd.types.ValueObject;

import java.util.HashSet;
import java.util.List;

/** Les centres d'intérêt d'un joueur, dans son ordre (le premier est son univers principal) : 3 au plus, sans doublon. */
public record PlayerInterests(List<InterestCode> codes) implements ValueObject {

    public static final int MAX_SIZE = 3;

    public PlayerInterests {
        codes = List.copyOf(codes);
        if (codes.size() > MAX_SIZE) {
            throw new PlayerValueProblems.InvalidInterestsProblem("At most " + MAX_SIZE + " interests are allowed");
        }
        if (new HashSet<>(codes).size() != codes.size()) {
            throw new PlayerValueProblems.InvalidInterestsProblem("Interest codes must be unique");
        }
    }

    public static PlayerInterests none() {
        return new PlayerInterests(List.of());
    }
}
