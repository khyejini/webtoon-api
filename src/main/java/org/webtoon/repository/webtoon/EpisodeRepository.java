package org.webtoon.repository.webtoon;

import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.webtoon.domain.webtoon.Episode;

import java.util.Optional;

public interface EpisodeRepository extends JpaRepository<Episode, Long> {


    /** 비관적 락 사용(중복 구매 방지) */
    Optional<Episode> findById(@Param("episodeId") Long episodeId);
}
