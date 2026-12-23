package com.joutio.player.domain.model;

import com.joutio.player.domain.exception.PlayerLockerProblems;
import com.joutio.player.domain.identifier.PlayerIdentifier;
import org.jmolecules.ddd.types.ValueObject;

import java.util.Arrays;
import java.util.EnumSet;
import java.util.List;
import java.util.Set;

/**
 * Les styles d'avatar d'un casier : ceux qu'une récompense a débloqués, et le Premium en cours. Seule règle de l'accès
 * aux styles ({@link AvatarStyle#access()}) : le casier la juge pour porter un style et la sert pour l'éditeur.
 *
 * @param rewarded styles débloqués par une récompense, gardés pour toujours
 * @param premium  le Premium ouvre ses styles tant qu'il dure
 */
public record LockerStyles(Set<AvatarStyle> rewarded, boolean premium) implements ValueObject {

    public LockerStyles {
        rewarded = rewarded.isEmpty() ? Set.of() : Set.copyOf(EnumSet.copyOf(rewarded));
    }

    public static LockerStyles none() {
        return new LockerStyles(Set.of(), false);
    }

    public LockerStyles withRewarded(AvatarStyle style) {
        EnumSet<AvatarStyle> next = EnumSet.of(style);
        next.addAll(rewarded);
        return new LockerStyles(next, premium);
    }

    public LockerStyles withPremium(boolean value) {
        return new LockerStyles(rewarded, value);
    }

    public AvatarStyleState stateOf(AvatarStyle style) {
        return switch (style.access()) {
            case FREE -> AvatarStyleState.AVAILABLE;
            case REWARD_OR_PREMIUM -> premium || rewarded.contains(style)
                    ? AvatarStyleState.AVAILABLE
                    : AvatarStyleState.REWARD_LOCKED;
            case PREMIUM -> premium ? AvatarStyleState.AVAILABLE : AvatarStyleState.PREMIUM_LOCKED;
        };
    }

    /** L'état de chaque style, dans l'ordre du catalogue. */
    public List<StyleAccess> all() {
        return Arrays.stream(AvatarStyle.values())
                .map(style -> new StyleAccess(style, stateOf(style)))
                .toList();
    }

    /** Refuse un style que le joueur ne peut pas porter. */
    public void require(PlayerIdentifier playerId, AvatarStyle style) {
        switch (stateOf(style)) {
            case AVAILABLE -> {
            }
            case REWARD_LOCKED -> throw new PlayerLockerProblems.AvatarStyleLockedProblem(playerId, style);
            case PREMIUM_LOCKED -> throw new PlayerLockerProblems.PremiumRequiredProblem(playerId);
        }
    }

    /** Un style et ce que le joueur peut en faire. */
    public record StyleAccess(AvatarStyle style, AvatarStyleState state) implements ValueObject {
    }
}
