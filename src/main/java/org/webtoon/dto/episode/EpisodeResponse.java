package org.webtoon.dto.episode;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import org.webtoon.domain.webtoon.Episode;

import java.time.LocalDateTime;

@Data
@Schema(description = "에피소드 응답 정보")
public class EpisodeResponse {

    @Schema(description = "에피소드 ID", example = "1")
    private final Long episodeId;

    @Schema(description = "웹툰 ID", example = "1")
    private final Long webtoonId;

    @Schema(description = "에피소드 회차", example = "3")
    private final Integer episodeNo;

    @Schema(description = "회차 제목", example = "3화 - 첫 만남")
    private final String title;

    @Schema(description = "회차 가격", example = "200")
    private final Integer price;

    @Schema(description = "등록 일시", example = "2026-02-07T12:00:00")
    private final LocalDateTime regDttm;

    @Schema(description = "최종 수정 일시", example = "2026-02-07T12:00:00")
    private final LocalDateTime modDttm;

    public static EpisodeResponse allEpisodeInfo(Episode episode) {
        return new EpisodeResponse(
                episode.getEpisodeId(),
                episode.getToonId(),
                episode.getEpisodeNo(),
                episode.getEpisodeTitle(),
                episode.getPrice(),
                episode.getRegDttm(),
                episode.getModDttm()
        );
    }
}
