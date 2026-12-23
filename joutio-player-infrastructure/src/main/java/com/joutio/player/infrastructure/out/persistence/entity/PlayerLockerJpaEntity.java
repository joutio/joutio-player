package com.joutio.player.infrastructure.out.persistence.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.Setter;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

import java.util.List;
import java.util.Map;

/** Read model du casier d'un joueur ({@code PlayerLocker}) ; l'état des styles se recalcule à la lecture. */
@Getter
@Setter
@Entity
@Table(name = "player_locker")
public class PlayerLockerJpaEntity {

    @Id
    @Column(name = "user_id", nullable = false)
    private String playerId;

    @Column(name = "avatar_style", length = 32)
    private String avatarStyle;

    @JdbcTypeCode(SqlTypes.JSON)
    @Column(name = "avatar_traits", columnDefinition = "jsonb")
    private Map<String, String> avatarTraits;

    @Column(name = "title_topic_id")
    private String titleTopicId;

    @Column(name = "title_tier", length = 32)
    private String titleTier;

    @JdbcTypeCode(SqlTypes.JSON)
    @Column(name = "rewarded_styles", columnDefinition = "jsonb", nullable = false)
    private List<String> rewardedStyles;

    @Column(name = "premium", nullable = false)
    private boolean premium;

    @Column(name = "version", nullable = false)
    private long version;
}
