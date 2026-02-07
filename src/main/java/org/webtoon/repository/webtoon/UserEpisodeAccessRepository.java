package org.webtoon.repository.webtoon;

import org.springframework.data.jpa.repository.JpaRepository;
import org.webtoon.domain.webtoon.UserEpisodeAccess;

import java.util.Optional;

public interface UserEpisodeAccessRepository extends JpaRepository<UserEpisodeAccess, Long> {

    Optional<UserEpisodeAccess> findByUserIdAndEpisodeId(Long userId, Long episodeId);
}
