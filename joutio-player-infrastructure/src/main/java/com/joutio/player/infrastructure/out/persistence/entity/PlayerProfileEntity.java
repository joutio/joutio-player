package com.joutio.player.infrastructure.out.persistence.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.Setter;

/** Read model du profil public ({@code ProfileResponse}). */
@Getter
@Setter
@Entity
@Table(name = "player_profile")
public class PlayerProfileEntity {

    @Id
    @Column(name = "user_id", length = 255, nullable = false)
    private String userId;

    @Column(name = "pseudonym", length = 100, nullable = false)
    private String pseudonym;

    @Column(name = "avatar_options", length = 2000)
    private String avatarOptions;

    @Column(name = "bio", length = 300)
    private String bio;

    @Column(name = "country", length = 2)
    private String country;

    @Column(name = "banner_url", length = 1024)
    private String bannerUrl;

    @Column(name = "equipped_title", length = 128)
    private String equippedTitle;

    @Column(name = "version", nullable = false)
    private long version;
}
