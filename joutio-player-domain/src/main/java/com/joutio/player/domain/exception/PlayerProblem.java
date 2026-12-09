package com.joutio.player.domain.exception;

import com.joutio.microservice.core.domain.exception.BaseProblem;
import com.joutio.microservice.core.domain.exception.ProblemCategory;
import lombok.Getter;

import java.util.HashMap;
import java.util.Map;

/** Problème métier d'un joueur : son identifiant est dans le contexte. */
@Getter
public abstract class PlayerProblem extends BaseProblem {

    private final String playerId;

    protected PlayerProblem(String playerId,
                            String type,
                            ProblemCategory category,
                            String title,
                            String detail,
                            Map<String, Object> context) {
        super(type, category, title, detail, withPlayer(context, playerId));
        this.playerId = playerId;
    }

    private static Map<String, Object> withPlayer(Map<String, Object> context, String playerId) {
        Map<String, Object> merged = new HashMap<>();
        if (context != null) {
            merged.putAll(context);
        }
        merged.put("playerId", playerId);
        return merged;
    }
}
