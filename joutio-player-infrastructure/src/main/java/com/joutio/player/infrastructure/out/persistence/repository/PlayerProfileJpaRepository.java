package com.joutio.player.infrastructure.out.persistence.repository;

import com.joutio.player.infrastructure.out.persistence.entity.PlayerProfileEntity;
import org.springframework.data.domain.Limit;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Collection;
import java.util.List;

public interface PlayerProfileJpaRepository extends JpaRepository<PlayerProfileEntity, String> {

    List<PlayerProfileEntity> findByPseudonymContainingIgnoreCaseOrderByPseudonymAsc(String nameQuery, Limit limit);

    @Query("""
            select p.bannerUrl, count(p)
            from PlayerProfileEntity p
            where p.bannerUrl in :urls
            group by p.bannerUrl
            """)
    List<Object[]> countByBannerUrlIn(@Param("urls") Collection<String> urls);
}
