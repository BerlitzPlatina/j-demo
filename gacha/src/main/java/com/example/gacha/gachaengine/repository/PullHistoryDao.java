package com.example.gacha.gachaengine.repository;

import java.util.List;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import com.example.gacha.gachaengine.entity.PullHistory;

/**
 * Pull history Dao. A history only grows, so every read of its rows is paged or limited; "newest"
 * is the id, which unlike {@code createdAt} is unique even within one multi-pull.
 */
@Repository
public interface PullHistoryDao extends JpaRepository<PullHistory, Long> {

    Page<PullHistory> findByUserCode(String userCode, Pageable pageable);

    Page<PullHistory> findByUserCodeAndBannerId(String userCode, Long bannerId, Pageable pageable);

    Page<PullHistory> findByUserCodeAndRarityGreaterThanEqual(String userCode, Integer rarity, Pageable pageable);

    @Query("SELECT p FROM PullHistory p WHERE p.userCode = ?1 AND p.bannerId = ?2 ORDER BY p.id DESC LIMIT ?3")
    List<PullHistory> findLatestByUserCodeAndBannerId(String userCode, Long bannerId, int limit);

    /** One row per rarity pulled, so the statistics never load the history itself. */
    @Query("""
            select p.rarity as rarity, count(p) as pulls, max(p.id) as lastPullId
            from PullHistory p
            where p.userCode = :userCode and p.bannerId = :bannerId
            group by p.rarity
            """)
    List<RaritySummary> summarizeByRarity(@Param("userCode") String userCode, @Param("bannerId") Long bannerId);

    /** How many pulls came after the given one. */
    long countByUserCodeAndBannerIdAndIdGreaterThan(String userCode, Long bannerId, Long id);

    long countByUserCodeAndBannerId(String userCode, Long bannerId);

    @Query("SELECT COUNT(p) FROM PullHistory p WHERE p.userCode = ?1 AND p.bannerId = ?2 AND p.isFeatured = true")
    long countFeaturedByUserCodeAndBannerId(String userCode, Long bannerId);

    /** Projection of {@link #summarizeByRarity}. */
    interface RaritySummary {

        Integer getRarity();

        long getPulls();

        Long getLastPullId();
    }
}
