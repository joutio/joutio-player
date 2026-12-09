package com.joutio.player.domain.port.out;

import com.joutio.player.domain.identifier.PlayerIdentifier;
import com.joutio.player.domain.identifier.TopicIdentifier;
import com.joutio.player.domain.query.PlayerBlock;
import com.joutio.player.domain.query.PlayerFollow;
import com.joutio.player.domain.query.PlayerTopicFollow;
import com.joutio.microservice.core.infrastructure.in.api.request.SearchRequest;
import com.joutio.microservice.core.infrastructure.in.api.response.SearchResponse;
import org.jmolecules.architecture.hexagonal.SecondaryPort;

import java.util.List;
import java.util.Optional;

/** Read model des suivis de joueurs et de sujets et des blocages : une ligne par paire, gardée après la fin. */
@SecondaryPort
public interface RelationRepositoryPort {

    void saveFollow(PlayerFollow follow);

    Optional<PlayerFollow> findFollow(PlayerIdentifier followerId, PlayerIdentifier followedId);

    /** Suivis en cours seulement, par la recherche du SDK ; plus récents d'abord sans tri demandé. */
    SearchResponse<PlayerFollow> searchFollows(SearchRequest request);

    /** Suivis, en cours ou non, où le joueur est suiveur ou suivi. */
    List<PlayerFollow> findFollowsInvolving(PlayerIdentifier playerId);

    void saveTopicFollow(PlayerTopicFollow follow);

    Optional<PlayerTopicFollow> findTopicFollow(PlayerIdentifier playerId, TopicIdentifier topicId);

    /** Sujets suivis en cours, les plus récents d'abord, {@code limit} au plus. */
    List<PlayerTopicFollow> followedTopics(PlayerIdentifier playerId, int limit);

    /** Suivis de sujets du joueur, en cours ou non. */
    List<PlayerTopicFollow> findTopicFollowsOf(PlayerIdentifier playerId);

    void saveBlock(PlayerBlock block);

    Optional<PlayerBlock> findBlock(PlayerIdentifier blockerId, PlayerIdentifier blockedId);

    /** Blocages en cours de {@code blockerId}, du plus récent au plus ancien. */
    List<PlayerBlock> blockedBy(PlayerIdentifier blockerId);

    /** Blocages en cours qui visent {@code blockedId}. */
    List<PlayerBlock> blocking(PlayerIdentifier blockedId);

    /** Blocages, en cours ou non, où le joueur est bloqueur ou bloqué. */
    List<PlayerBlock> findBlocksInvolving(PlayerIdentifier playerId);

    /** Efface tous les suivis et blocages (remise à zéro de la projection). */
    void deleteAll();

    /** Efface les suivis de joueurs et de sujets et les blocages où le joueur apparaît. */
    void deleteInvolving(PlayerIdentifier playerId);
}
