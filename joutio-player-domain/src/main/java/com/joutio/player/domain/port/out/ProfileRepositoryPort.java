package com.joutio.player.domain.port.out;

import com.joutio.player.domain.model.ImageReferenceCount;
import com.joutio.player.domain.model.PlayerProfile;
import com.joutio.player.domain.model.PlayerSettings;

import java.util.List;
import java.util.Optional;

/** Port sortant - read models du profil public ({@code player_profile}) et des réglages ({@code player_settings}). */
public interface ProfileRepositoryPort {

    void saveProfile(PlayerProfile profile);

    Optional<PlayerProfile> findProfile(String userId);

    /** Pseudonymes qui contiennent {@code nameQuery} (insensible à la casse), ordre alphabétique. */
    List<PlayerProfile> findSuggestions(String nameQuery, int limit);

    /** Pour chaque URL demandée et référencée, le nombre de bannières qui l'utilisent. */
    List<ImageReferenceCount> countReferencesByBannerUrls(List<String> imageUrls);

    void saveSettings(PlayerSettings settings);

    Optional<PlayerSettings> findSettings(String userId);
}
