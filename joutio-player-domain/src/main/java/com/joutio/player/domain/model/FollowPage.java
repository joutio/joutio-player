package com.joutio.player.domain.model;

import java.util.List;

/**
 * Une page d'abonnements ou d'abonnés : les ids des joueurs, les plus récemment suivis d'abord. Le client compose
 * chaque ligne par les ressources du joueur.
 *
 * @param total nombre total d'abonnements dans ce sens
 */
public record FollowPage(List<String> userIds, int page, int size, long total) {
}
