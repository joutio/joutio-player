package com.joutio.player.infrastructure.out.persistence.repository;

import com.joutio.player.infrastructure.out.persistence.entity.PlayerBlockEntity;
import com.joutio.player.infrastructure.out.persistence.entity.PlayerBlockKey;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface PlayerBlockJpaRepository extends JpaRepository<PlayerBlockEntity, PlayerBlockKey> {

    List<PlayerBlockEntity> findByBlockerIdAndBlockedTrueOrderByChangedAtDesc(String blockerId);

    @Query("""
            select case when b.blockerId = :userId then b.blockedId else b.blockerId end
            from PlayerBlockEntity b
            where b.blocked = true and (b.blockerId = :userId or b.blockedId = :userId)
            """)
    List<String> findRelations(@Param("userId") String userId);
}
