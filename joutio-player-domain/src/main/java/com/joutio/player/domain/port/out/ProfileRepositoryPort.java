package com.joutio.player.domain.port.out;

import com.joutio.player.domain.model.ImageReferenceCount;
import com.joutio.player.domain.model.ProfileResponse;
import com.joutio.player.domain.model.ProfileSettingsResponse;

import java.util.List;
import java.util.Optional;

/** Port sortant - read models du profil public ({@code player_profile}) et des réglages ({@code player_settings}). */
public interface ProfileRepositoryPort {

    void saveProfile(ProfileResponse profile);

    Optional<ProfileResponse> findProfile(String userId);

    List<ProfileResponse> findProfiles(List<String> userIds);

    /** Pseudonymes qui contiennent {@code nameQuery} (insensible à la casse), ordre alphabétique. */
    List<ProfileResponse> findSuggestions(String nameQuery, int limit);

    /** Pour chaque URL demandée et référencée, le nombre de bannières qui l'utilisent. */
    List<ImageReferenceCount> countReferencesByBannerUrls(List<String> imageUrls);

    void saveSettings(ProfileSettingsResponse settings);

    Optional<ProfileSettingsResponse> findSettings(String userId);
}
