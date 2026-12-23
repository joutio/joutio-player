package com.joutio.player.infrastructure.out.persistence.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.Setter;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

import java.util.Map;

/** Read model du profil public ({@code PlayerProfile}). */
@Getter
@Setter
@Entity
@Table(name = "player_profile")
public class PlayerProfileJpaEntity {

    @Id
    @Column(name = "user_id", nullable = false)
    private String playerId;

    @Column(name = "pseudonym", length = 100, nullable = false)
    private String pseudonym;

    @Column(name = "avatar_style", length = 32)
    private String avatarStyle;

    @JdbcTypeCode(SqlTypes.JSON)
    @Column(name = "avatar_traits", columnDefinition = "jsonb")
    private Map<String, String> avatarTraits;

    @Column(name = "bio", length = 300)
    private String bio;

    @Column(name = "country", length = 2)
    private String country;

    @Column(name = "banner_url", length = 1024)
    private String bannerUrl;

    @Column(name = "equipped_title_topic_id")
    private String equippedTitleTopicId;

    @Column(name = "equipped_title_tier", length = 32)
    private String equippedTitleTier;

    @Column(name = "premium", nullable = false)
    private boolean premium;

    @Column(name = "suspended", nullable = false)
    private boolean suspended;

    @Column(name = "version", nullable = false)
    private long version;
}
