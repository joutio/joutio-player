package com.joutio.player.domain.model;

import com.joutio.player.domain.exception.PlayerLockerProblems;
import com.joutio.player.domain.identifier.PlayerIdentifier;
import com.joutio.player.domain.identifier.TopicIdentifier;
import org.jmolecules.ddd.types.ValueObject;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Les paliers de maîtrise atteints par sujet, dans l'ordre où ils l'ont été : player ne connaît pas l'ordre des paliers
 * (ceux de progression), le plus haut d'un sujet est le dernier atteint.
 */
public record ReachedTitles(Map<TopicIdentifier, List<TitleTier>> byTopic) implements ValueObject {

    public ReachedTitles {
        Map<TopicIdentifier, List<TitleTier>> copy = new LinkedHashMap<>();
        byTopic.forEach((topicId, tiers) -> copy.put(topicId, List.copyOf(tiers)));
        byTopic = Map.copyOf(copy);
    }

    public static ReachedTitles none() {
        return new ReachedTitles(Map.of());
    }

    public boolean contains(TopicIdentifier topicId, TitleTier tier) {
        return byTopic.getOrDefault(topicId, List.of()).contains(tier);
    }

    public ReachedTitles with(TopicIdentifier topicId, TitleTier tier) {
        Map<TopicIdentifier, List<TitleTier>> next = new LinkedHashMap<>(byTopic);
        List<TitleTier> tiers = new ArrayList<>(next.getOrDefault(topicId, List.of()));
        tiers.add(tier);
        next.put(topicId, tiers);
        return new ReachedTitles(next);
    }

    /** Refuse un titre dont le palier n'est pas atteint ; le refus donne le plus haut atteint du sujet. */
    public void require(PlayerIdentifier playerId, EquippedTitle title) {
        if (contains(title.topicId(), title.tier())) {
            return;
        }
        List<TitleTier> tiers = byTopic.getOrDefault(title.topicId(), List.of());
        String highest = tiers.isEmpty() ? "NONE" : tiers.getLast().value();
        throw new PlayerLockerProblems.TitleNotEarnedProblem(playerId, title, highest);
    }
}
