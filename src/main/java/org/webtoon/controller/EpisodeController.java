package org.webtoon.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import org.webtoon.dto.common.ApiResponse;
import org.webtoon.dto.episode.EpisodeResponse;
import org.webtoon.exception.ErrorCode;
import org.webtoon.exception.WebtoonException;
import org.webtoon.service.episode.EpisodeService;

@Tag(name = "Episode", description = "에피소드 API")
@RestController
@RequestMapping("/api/users/{userId}/episodes")
public class EpisodeController {

    @Autowired
    private EpisodeService episodeService;

    @Operation(summary = "에피소드 조회", description = "구매 완료된 에피소드의 정보를 조회합니다.")
    @GetMapping("/{episodeId}")
    public ApiResponse<EpisodeResponse> getEpisode(
            @Parameter(description = "사용자 ID", example = "1")
            @PathVariable Long userId,
            @Parameter(description = "에피소드 ID", example = "3")
            @PathVariable Long episodeId) {
        if (userId == null || userId <= 0 || episodeId == null || episodeId <= 0) {
            throw new WebtoonException(ErrorCode.INVALID_PARAMETER);
        }
        return ApiResponse.success(episodeService.getEpisode(userId, episodeId));
    }

    @Operation( summary = "에피소드 구매"
                , description = "사용자가 에피소드를 구매합니다. 이미 구매 완료된 에피소드는 중복 구매할 수 없습니다.")
    @PostMapping("/{episodeId}/purchase")
    public ApiResponse<Void> purchaseEpisode (
            @Parameter(description = "사용자 ID", example = "1")
            @PathVariable Long userId,
            @Parameter(description = "에피소드 ID", example = "3")
            @PathVariable Long episodeId) {
        if (userId == null || userId <= 0 || episodeId == null || episodeId <= 0) {
            throw new WebtoonException(ErrorCode.INVALID_PARAMETER);
        }
        episodeService.purchaseEpisode(userId, episodeId);
        return ApiResponse.success(null);
    }
}
