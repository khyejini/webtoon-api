package org.webtoon.domain.webtoon;

import jakarta.persistence.*;
import lombok.Getter;
import org.webtoon.domain.common.BaseTimeEntity;

import java.time.LocalDateTime;

@Entity
@Getter
@Table(
        name = "USER_EPISODE_ACCESS"
        , uniqueConstraints = {
                    @UniqueConstraint(name = "UK_USER_EPISODE_ACCESS", columnNames = {"USER_ID", "EPISODE_ID"})
          }
        , indexes = {
                    @Index(name = "IDX_USER_PURCHASE_HIST_001", columnList = "USER_ID, LAST_ACCESS_DTTM")
          }
)
public class UserEpisodeAccess extends BaseTimeEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long userEpisodeAccessId;

    @Column(name = "USER_ID", nullable = false, updatable = false)
    private Long userId;

    @Column(name = "EPISODE_ID", nullable = false, updatable = false)
    private Long episodeId;

    @Column(name = "FIRST_ACCESS_DTTM", nullable = false)
    private LocalDateTime firstAccessDttm;

    @Column(name = "LAST_ACCESS_DTTM", nullable = false)
    private LocalDateTime lastAccessDttm;

    @Column(name = "ACCESS_COUNT", nullable = false)
    private Integer accessCount;

    public static UserEpisodeAccess createFirstAccess(Long userId, Long episodeId) {
        UserEpisodeAccess access = new UserEpisodeAccess();
        access.userId = userId;
        access.episodeId = episodeId;
        access.firstAccessDttm = LocalDateTime.now();
        access.lastAccessDttm = LocalDateTime.now();
        access.accessCount = 1;
        return access;
    }

    public void updateAccess() {
        this.lastAccessDttm = LocalDateTime.now();
        this.accessCount += 1;
    }
}
