package org.webtoon.domain.webtoon;

import jakarta.persistence.*;
import lombok.Getter;
import org.webtoon.domain.common.BaseTimeEntity;

@Entity
@Getter
@Table(
        name="EPISODE"
        , uniqueConstraints = {
                    @UniqueConstraint(name = "UK_EPISODE", columnNames = {"TOON_ID", "EPISODE_NO"})
          }
)
public class Episode extends BaseTimeEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "EPISODE_ID")
    private Long episodeId;

    @Column(name = "TOON_ID", nullable = false, updatable = false)
    private Long toonId;

    @Column(name = "CONTENT_ID", nullable = false, updatable = false)
    private Long contentId;

    @Column(name = "EPISODE_NO", nullable = false)
    private Integer episodeNo;

    @Column(name = "EPISODE_TITLE", nullable = false, length = 200)
    private String episodeTitle;

    @Column(name = "PRICE", nullable = false)
    private Integer price;

    @Column(name = "OPEN_YN", nullable = false, length = 1, columnDefinition = "CHAR")
    private String openYn;
}
