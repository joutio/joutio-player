package com.joutio.player.infrastructure.out.persistence.adapter;

import com.joutio.microservice.core.domain.model.i18n.Language;
import com.joutio.player.domain.model.ImageReferenceCount;
import com.joutio.player.domain.model.PlayerProfile;
import com.joutio.player.domain.model.PlayerSettings;
import com.joutio.player.domain.port.out.ProfileRepositoryPort;
import com.joutio.player.infrastructure.out.persistence.entity.PlayerProfileEntity;
import com.joutio.player.infrastructure.out.persistence.entity.PlayerSettingsEntity;
import com.joutio.player.infrastructure.out.persistence.repository.PlayerProfileJpaRepository;
import com.joutio.player.infrastructure.out.persistence.repository.PlayerSettingsJpaRepository;
import org.springframework.data.domain.Limit;
import org.springframework.stereotype.Component;

import java.util.Arrays;
import java.util.List;
import java.util.Optional;

@Component
public class ProfileRepositoryAdapter implements ProfileRepositoryPort {

    private final PlayerProfileJpaRepository profiles;
    private final PlayerSettingsJpaRepository settings;

    public ProfileRepositoryAdapter(PlayerProfileJpaRepository profiles, PlayerSettingsJpaRepository settings) {
        this.profiles = profiles;
        this.settings = settings;
    }

    @Override
    public void saveProfile(PlayerProfile profile) {
        PlayerProfileEntity entity = new PlayerProfileEntity();
        entity.setUserId(profile.userId());
        entity.setPseudonym(profile.pseudonym());
        entity.setAvatarOptions(profile.avatarOptions());
        entity.setBio(profile.bio());
        entity.setCountry(profile.country());
        entity.setBannerUrl(profile.bannerUrl());
        entity.setEquippedTitle(profile.equippedTitle());
        entity.setVersion(profile.version());
        profiles.save(entity);
    }

    @Override
    public Optional<PlayerProfile> findProfile(String userId) {
        return profiles.findById(userId).map(ProfileRepositoryAdapter::toProfile);
    }

    @Override
    public List<PlayerProfile> findSuggestions(String nameQuery, int limit) {
        return profiles.findByPseudonymContainingIgnoreCaseOrderByPseudonymAsc(nameQuery, Limit.of(limit)).stream()
                .map(ProfileRepositoryAdapter::toProfile)
                .toList();
    }

    @Override
    public List<ImageReferenceCount> countReferencesByBannerUrls(List<String> imageUrls) {
        return imageUrls.isEmpty() ? List.of() : profiles.countByBannerUrlIn(imageUrls).stream()
                .map(row -> new ImageReferenceCount((String) row[0], ((Number) row[1]).longValue()))
                .toList();
    }

    @Override
    public void saveSettings(PlayerSettings value) {
        PlayerSettingsEntity entity = new PlayerSettingsEntity();
        entity.setUserId(value.userId());
        entity.setLanguage(value.language().code());
        entity.setInterests(String.join(",", value.interests()));
        entity.setAutoTrainOnTimeout(value.autoTrainOnTimeout());
        entity.setOnboardingCompletedAt(value.onboardingCompletedAt());
        entity.setVersion(value.version());
        settings.save(entity);
    }

    @Override
    public Optional<PlayerSettings> findSettings(String userId) {
        return settings.findById(userId).map(entity -> new PlayerSettings(
                entity.getUserId(),
                Language.fromCode(entity.getLanguage()),
                entity.getInterests().isEmpty() ? List.of() : Arrays.asList(entity.getInterests().split(",")),
                entity.isAutoTrainOnTimeout(),
                entity.getOnboardingCompletedAt(),
                entity.getVersion()));
    }

    private static PlayerProfile toProfile(PlayerProfileEntity entity) {
        return new PlayerProfile(entity.getUserId(), entity.getPseudonym(), entity.getAvatarOptions(),
                entity.getBio(), entity.getCountry(), entity.getBannerUrl(), entity.getEquippedTitle(),
                entity.getVersion());
    }
}
