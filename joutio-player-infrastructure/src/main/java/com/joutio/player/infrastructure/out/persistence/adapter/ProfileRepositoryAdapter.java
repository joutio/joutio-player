package com.joutio.player.infrastructure.out.persistence.adapter;

import com.joutio.player.domain.identifier.PlayerIdentifier;
import com.joutio.player.domain.identifier.TopicIdentifier;
import com.joutio.player.domain.model.EquippedTitle;
import com.joutio.player.domain.port.out.ProfileRepositoryPort;
import com.joutio.player.domain.query.PlayerProfile;
import com.joutio.player.domain.query.PlayerSettings;
import com.joutio.player.infrastructure.out.persistence.entity.PlayerProfileJpaEntity;
import com.joutio.player.infrastructure.out.persistence.entity.PlayerSettingsJpaEntity;
import com.joutio.player.infrastructure.out.persistence.repository.PlayerProfileJpaRepository;
import com.joutio.player.infrastructure.out.persistence.repository.PlayerSettingsJpaRepository;
import com.joutio.microservice.core.domain.model.i18n.Language;
import org.jmolecules.architecture.hexagonal.SecondaryAdapter;
import org.springframework.data.domain.Limit;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.util.Arrays;
import java.util.List;
import java.util.Optional;

@Component
@SecondaryAdapter
public class ProfileRepositoryAdapter implements ProfileRepositoryPort {

    private final PlayerProfileJpaRepository profiles;
    private final PlayerSettingsJpaRepository settings;

    public ProfileRepositoryAdapter(PlayerProfileJpaRepository profiles, PlayerSettingsJpaRepository settings) {
        this.profiles = profiles;
        this.settings = settings;
    }

    @Override
    @Transactional
    public void saveProfile(PlayerProfile profile) {
        PlayerProfileJpaEntity entity = new PlayerProfileJpaEntity();
        entity.setPlayerId(profile.playerId().value());
        entity.setPseudonym(profile.pseudonym());
        entity.setAvatarOptions(profile.avatarOptions());
        entity.setBio(profile.bio());
        entity.setCountry(profile.country());
        entity.setBannerUrl(profile.bannerUrl());
        EquippedTitle title = profile.equippedTitle();
        if (title != null) {
            entity.setEquippedTitleTopicId(title.topicId().value());
            entity.setEquippedTitleTier(title.tier());
        }
        entity.setVersion(profile.version());
        profiles.save(entity);
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<PlayerProfile> findProfile(PlayerIdentifier playerId) {
        return profiles.findById(playerId.value()).map(ProfileRepositoryAdapter::toProfile);
    }

    @Override
    @Transactional(readOnly = true)
    public List<PlayerProfile> findSuggestions(String nameQuery, int limit) {
        return profiles.findByPseudonymContainingIgnoreCaseOrderByPseudonymAsc(nameQuery, Limit.of(limit)).stream()
                .map(ProfileRepositoryAdapter::toProfile)
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public long countBannerReferences(String bannerUrl) {
        return profiles.countByBannerUrl(bannerUrl);
    }

    @Override
    @Transactional
    public void saveSettings(PlayerSettings value) {
        PlayerSettingsJpaEntity entity = new PlayerSettingsJpaEntity();
        entity.setPlayerId(value.playerId().value());
        entity.setLanguage(value.language().code());
        entity.setInterests(String.join(",", value.interests()));
        entity.setAutoTrainOnTimeout(value.autoTrainOnTimeout());
        entity.setOnboardingCompletedAt(value.onboardingCompletedAt());
        entity.setVersion(value.version());
        settings.save(entity);
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<PlayerSettings> findSettings(PlayerIdentifier playerId) {
        return settings.findById(playerId.value()).map(ProfileRepositoryAdapter::toSettings);
    }

    @Override
    @Transactional
    public void delete(PlayerIdentifier playerId) {
        profiles.deleteById(playerId.value());
        settings.deleteById(playerId.value());
    }

    private static PlayerProfile toProfile(PlayerProfileJpaEntity entity) {
        EquippedTitle title = null;
        if (entity.getEquippedTitleTopicId() != null) {
            title = new EquippedTitle(new TopicIdentifier(entity.getEquippedTitleTopicId()), entity.getEquippedTitleTier());
        }
        return new PlayerProfile(
                new PlayerIdentifier(entity.getPlayerId()),
                entity.getPseudonym(),
                entity.getAvatarOptions(),
                entity.getBio(),
                entity.getCountry(),
                entity.getBannerUrl(),
                title,
                entity.getVersion());
    }

    private static PlayerSettings toSettings(PlayerSettingsJpaEntity entity) {
        List<String> interests = List.of();
        if (!entity.getInterests().isEmpty()) {
            interests = Arrays.asList(entity.getInterests().split(","));
        }
        return new PlayerSettings(
                new PlayerIdentifier(entity.getPlayerId()),
                Language.fromCode(entity.getLanguage()),
                interests,
                entity.isAutoTrainOnTimeout(),
                entity.getOnboardingCompletedAt(),
                entity.getVersion());
    }
}
