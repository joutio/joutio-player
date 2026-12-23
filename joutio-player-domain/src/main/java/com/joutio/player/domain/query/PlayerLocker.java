package com.joutio.player.domain.query;

import com.joutio.player.domain.event.PlayerLockerEvent;
import com.joutio.player.domain.identifier.PlayerIdentifier;
import com.joutio.player.domain.model.AvatarStyle;
import com.joutio.player.domain.model.EquippedTitle;
import com.joutio.player.domain.model.LockerStyles;
import com.joutio.player.domain.model.PlayerAvatar;
import org.jmolecules.architecture.cqrs.QueryModel;
import org.jspecify.annotations.Nullable;

import java.util.List;
import java.util.Set;

/**
 * Le casier d'un joueur, servi à lui seul ({@code GetPlayerLockerQuery}) : ce qu'il porte et l'état de chaque style
 * d'avatar, jugé par la règle du casier. Construit par la projection depuis les faits du casier.
 *
 * @param rewarded styles débloqués par une récompense
 * @param premium  le Premium ouvre ses styles
 * @param styles   chaque style et ce que le joueur peut en faire, dans l'ordre du catalogue
 * @param version  séquence du dernier fait appliqué ; -1 : casier vide
 */
@QueryModel
public record PlayerLocker(
        PlayerIdentifier playerId,
        @Nullable PlayerAvatar avatar,
        @Nullable EquippedTitle title,
        Set<AvatarStyle> rewarded,
        boolean premium,
        List<LockerStyles.StyleAccess> styles,
        long version
) {

    public PlayerLocker {
        rewarded = Set.copyOf(rewarded);
        styles = List.copyOf(styles);
    }

    public static PlayerLocker empty(PlayerIdentifier playerId) {
        return of(playerId, null, null, LockerStyles.none(), -1);
    }

    /** Le casier après {@code event}, de séquence {@code sequence}. */
    public PlayerLocker apply(PlayerLockerEvent event, long sequence) {
        LockerStyles current = new LockerStyles(rewarded, premium);
        return switch (event) {
            case PlayerLockerEvent.PlayerAvatarWornEvent worn -> of(playerId, worn.avatar(), title, current, sequence);
            case PlayerLockerEvent.PlayerAvatarTakenOffEvent _ -> of(playerId, null, title, current, sequence);
            case PlayerLockerEvent.PlayerTitleWornEvent worn -> of(playerId, avatar, worn.title(), current, sequence);
            case PlayerLockerEvent.PlayerTitleTakenOffEvent _ -> of(playerId, avatar, null, current, sequence);
            case PlayerLockerEvent.PremiumCosmeticsGrantedEvent _ ->
                    of(playerId, avatar, title, current.withPremium(true), sequence);
            case PlayerLockerEvent.PremiumCosmeticsWithdrawnEvent _ ->
                    of(playerId, avatar, title, current.withPremium(false), sequence);
            case PlayerLockerEvent.RewardStyleAddedEvent added ->
                    of(playerId, avatar, title, current.withRewarded(added.style()), sequence);
            case PlayerLockerEvent.ReachedTitleAddedEvent _ -> of(playerId, avatar, title, current, sequence);
        };
    }

    private static PlayerLocker of(PlayerIdentifier playerId,
                                   @Nullable PlayerAvatar avatar,
                                   @Nullable EquippedTitle title,
                                   LockerStyles styles,
                                   long version) {
        return new PlayerLocker(playerId, avatar, title, styles.rewarded(), styles.premium(), styles.all(), version);
    }
}
