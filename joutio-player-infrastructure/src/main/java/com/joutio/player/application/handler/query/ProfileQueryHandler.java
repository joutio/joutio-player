package com.joutio.player.application.handler.query;

import com.joutio.player.application.port.out.ProfileRepositoryPort;
import com.joutio.player.application.port.out.PseudonymClaimPort;
import com.joutio.player.domain.model.Pseudonym;
import com.joutio.player.domain.query.ImageReferenceCount;
import com.joutio.player.domain.query.PlayerProfile;
import com.joutio.player.domain.query.PlayerSettings;
import com.joutio.player.domain.query.ProfileQuery;
import com.joutio.player.domain.query.PseudonymAvailability;
import org.axonframework.queryhandling.QueryHandler;
import org.jspecify.annotations.Nullable;
import org.springframework.stereotype.Component;

import java.util.List;

/** Profil public et réglages : les records construits par les projections, qui émettent ensuite leurs faits. */
@Component
public class ProfileQueryHandler {

    private final ProfileRepositoryPort profiles;
    private final PseudonymClaimPort claims;

    public ProfileQueryHandler(ProfileRepositoryPort profiles, PseudonymClaimPort claims) {
        this.profiles = profiles;
        this.claims = claims;
    }

    @QueryHandler
    public @Nullable PlayerProfile handle(ProfileQuery.GetProfileQuery query) {
        return profiles.findProfile(query.playerId()).orElse(null);
    }

    @QueryHandler
    public List<PlayerProfile> handle(ProfileQuery.GetProfilesByIdsQuery query) {
        return profiles.findProfiles(query.playerIds());
    }

    /** Valeurs par défaut à la version -1 tant que le joueur n'a rien réglé. */
    @QueryHandler
    public PlayerSettings handle(ProfileQuery.GetProfileSettingsQuery query) {
        return profiles.findSettings(query.playerId()).orElseGet(() -> PlayerSettings.defaults(query.playerId()));
    }

    @QueryHandler
    public List<PlayerProfile> handle(ProfileQuery.GetProfileSuggestionsQuery query) {
        return profiles.findSuggestions(query.nameQuery(), query.limit());
    }

    /** Les URL référencées seulement. */
    @QueryHandler
    public List<ImageReferenceCount> handle(ProfileQuery.CountImageReferencesQuery query) {
        return query.imageUrls().stream()
                .distinct()
                .map(url -> new ImageReferenceCount(url, profiles.countBannerReferences(url)))
                .filter(reference -> reference.count() > 0)
                .toList();
    }

    @QueryHandler
    public PseudonymAvailability handle(ProfileQuery.CheckPseudonymAvailabilityQuery query) {
        String candidate = query.pseudonym();
        if (!Pseudonym.isValid(candidate)) {
            return new PseudonymAvailability(candidate, false, false);
        }
        boolean available = claims.available(new Pseudonym(candidate), query.playerId());
        return new PseudonymAvailability(candidate, true, available);
    }
}
