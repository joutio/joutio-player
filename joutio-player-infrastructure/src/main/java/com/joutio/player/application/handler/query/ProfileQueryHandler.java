package com.joutio.player.application.handler.query;

import com.joutio.player.domain.model.ImageReferenceCount;
import com.joutio.player.domain.model.PlayerProfile;
import com.joutio.player.domain.model.ProfileRules;
import com.joutio.player.domain.model.PlayerSettings;
import com.joutio.player.domain.model.PseudonymAvailability;
import com.joutio.player.domain.port.out.ProfileRepositoryPort;
import com.joutio.player.domain.port.out.PseudonymClaimPort;
import com.joutio.player.domain.query.ProfileQuery;
import org.axonframework.queryhandling.QueryHandler;
import org.springframework.stereotype.Component;

import java.util.List;

/**
 * Profil public et réglages : les records tels qu'ils sont stockés, leurs événements émis par les projections.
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
    public PlayerProfile handle(ProfileQuery.GetProfileQuery query) {
        return profiles.findProfile(query.userId()).orElse(null);
    }

    /**
     * Valeurs par défaut à la version -1 tant que le joueur n'a rien réglé.
     */
    @QueryHandler
    public PlayerSettings handle(ProfileQuery.GetProfileSettingsQuery query) {
        return profiles.findSettings(query.userId()).orElseGet(() -> PlayerSettings.defaults(query.userId()));
    }

    @QueryHandler
    public List<PlayerProfile> handle(ProfileQuery.GetProfileSuggestionsQuery query) {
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
