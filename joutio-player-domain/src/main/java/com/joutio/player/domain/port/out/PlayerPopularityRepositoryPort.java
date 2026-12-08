package com.joutio.player.domain.port.out;

import com.joutio.player.domain.model.PlayerPopularity;
import java.util.Optional;

/** Port sortant - read model de la popularité des joueurs ({@code player_popularity}). */
public interface PlayerPopularityRepositoryPort {

    void save(PlayerPopularity popularity);

    Optional<PlayerPopularity> find(String userId);
}
