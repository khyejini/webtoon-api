package org.webtoon.repository.purchase;

import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.webtoon.domain.purchase.UserPurchaseHist;

import java.util.Optional;

public interface PurchaseRepository extends JpaRepository<UserPurchaseHist, Long> {

    /** 사용자가 에피소드 구매한 이력 조회 (락 없음) */
    Optional<UserPurchaseHist> findByUserIdAndEpisodeId(Long userId, Long episodeId);

    /** 사용자가 에피소드 구매한 이력 조회 (비관적 락) */
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("""
        SELECT uph
          FROM UserPurchaseHist uph
         WHERE uph.userId = :userId
           AND uph.episodeId = :episodeId
    """)
    Optional<UserPurchaseHist> findForUpdateByUserIdAndEpisodeId(Long userId, Long episodeId);
}
