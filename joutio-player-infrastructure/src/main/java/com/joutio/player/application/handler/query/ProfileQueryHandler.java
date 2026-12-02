package com.joutio.player.application.handler.query;

import com.joutio.player.domain.model.ImageReferenceCount;
import com.joutio.player.domain.model.ProfileResponse;
import com.joutio.player.domain.model.ProfileRules;
import com.joutio.player.domain.model.ProfileSettingsResponse;
import com.joutio.player.domain.model.PseudonymAvailability;
import com.joutio.player.domain.port.out.ProfileRepositoryPort;
import com.joutio.player.domain.port.out.PseudonymClaimPort;
import com.joutio.player.domain.query.ProfileQuery;
import org.axonframework.queryhandling.QueryHandler;
import org.springframework.stereotype.Component;

import java.util.List;

/**
 * Profil public et réglages : lectures des read models, changements émis par les projections.
 */
@Component
public class ProfileQueryHandler {

    private final ProfileRepositoryPort profiles;
    private final PseudonymClaimPort claims;

    public ProfileQueryHandler(ProfileRepositoryPort profiles, PseudonymClaimPort claims) {
        this.profiles = profiles;
        this.claims = claims;
    }

    @QueryHandler
    public ProfileResponse handle(ProfileQuery.GetProfileQuery query) {
        return profiles.findProfile(query.userId()).orElse(null);
    }

    /**
     * Valeurs par défaut à la version 0 tant que le joueur n'a rien réglé.
     */
    @QueryHandler
    public ProfileSettingsResponse handle(ProfileQuery.GetProfileSettingsQuery query) {
        return profiles.findSettings(query.userId()).orElseGet(() -> ProfileSettingsResponse.defaults(query.userId()));
    }

    @QueryHandler
    public List<ProfileResponse> handle(ProfileQuery.GetProfilesByIdsQuery query) {
        return profiles.findProfiles(query.userIds());
    }

    @QueryHandler
    public List<ProfileResponse> handle(ProfileQuery.GetProfileSuggestionsQuery query) {
        return profiles.findSuggestions(query.nameQuery(), query.limit());
    }

    @QueryHandler
    public List<ImageReferenceCount> handle(ProfileQuery.CountImageReferencesQuery query) {
        return profiles.countReferencesByBannerUrls(query.imageUrls());
    }

    @QueryHandler
    public PseudonymAvailability handle(ProfileQuery.CheckPseudonymAvailabilityQuery query) {
        String pseudonym = query.pseudonym();
        if (!ProfileRules.isValidPseudonym(pseudonym)) {
            return new PseudonymAvailability(pseudonym, false, false);
        }
        return new PseudonymAvailability(
                pseudonym,
                true,
                claims.available(
                        ProfileRules.pseudonymKey(pseudonym),
                        query.userId()
                )
        );
    }
}
