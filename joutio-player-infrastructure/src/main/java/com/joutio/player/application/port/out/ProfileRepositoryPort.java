package com.joutio.player.application.port.out;

import com.joutio.player.domain.identifier.PlayerIdentifier;
import com.joutio.player.domain.query.PlayerProfile;
import com.joutio.player.domain.query.PlayerSettings;
import org.jmolecules.architecture.hexagonal.SecondaryPort;

import java.util.List;
import java.util.Optional;

/** Read models du profil public ({@code player_profile}) et des réglages ({@code player_settings}). */
@SecondaryPort
public interface ProfileRepositoryPort {

    void saveProfile(PlayerProfile profile);

    Optional<PlayerProfile> findProfile(PlayerIdentifier playerId);

    /** Les profils de ces joueurs qui en ont un, dans un ordre quelconque. */
    List<PlayerProfile> findProfiles(List<PlayerIdentifier> playerIds);

    /** Pseudonymes qui contiennent {@code nameQuery} (insensible à la casse), ordre alphabétique. */
    List<PlayerProfile> findSuggestions(String nameQuery, int limit);

    /** Nombre de profils dont la bannière est {@code bannerUrl}. */
    long countBannerReferences(String bannerUrl);

    void saveSettings(PlayerSettings settings);

    Optional<PlayerSettings> findSettings(PlayerIdentifier playerId);

    /** Efface le profil et les réglages du joueur. */
    void delete(PlayerIdentifier playerId);
}
