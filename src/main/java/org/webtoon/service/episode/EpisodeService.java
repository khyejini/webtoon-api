package org.webtoon.service.episode;

import lombok.extern.slf4j.Slf4j;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.webtoon.domain.purchase.PurchaseStatus;
import org.webtoon.domain.purchase.UserPurchaseHist;
import org.webtoon.domain.webtoon.Episode;
import org.webtoon.dto.episode.EpisodeResponse;
import org.webtoon.domain.webtoon.UserEpisodeAccess;
import org.webtoon.exception.ErrorCode;
import org.webtoon.exception.WebtoonException;
import org.webtoon.repository.purchase.PurchaseRepository;
import org.webtoon.repository.user.UserRepository;
import org.webtoon.repository.webtoon.EpisodeRepository;
import org.webtoon.repository.webtoon.UserEpisodeAccessRepository;
import org.webtoon.service.purchase.PurchaseService;

@Slf4j
@Service
public class EpisodeService {

    private final EpisodeRepository episodeRepository;
    private final UserRepository userRepository;
    private final PurchaseRepository purchaseRepository;
    private final PurchaseService purchaseService;
    private final UserEpisodeAccessRepository userEpisodeAccessRepository;

    public EpisodeService(EpisodeRepository episodeRepository, UserRepository userRepository,
                          PurchaseRepository purchaseRepository, PurchaseService purchaseService,
                          UserEpisodeAccessRepository userEpisodeAccessRepository) {
        this.episodeRepository = episodeRepository;
        this.userRepository = userRepository;
        this.purchaseRepository = purchaseRepository;
        this.purchaseService = purchaseService;
        this.userEpisodeAccessRepository = userEpisodeAccessRepository;
    }


    @Transactional
    public EpisodeResponse getEpisode(Long userId, Long episodeId) {
        // 1. 구매 이력 확인
        UserPurchaseHist purchase = purchaseRepository.findByUserIdAndEpisodeId(userId, episodeId)
                .orElseThrow(() -> new WebtoonException(ErrorCode.NOT_PURCHASE_ERROR));

        // 2. 구매 완료 상태 확인
        if (!PurchaseStatus.COMPLETED.getCode().equals(purchase.getPurchaseStatus())) {
            throw new WebtoonException(ErrorCode.NOT_PURCHASE_ERROR);
        }

        // 3. 에피소드 조회
        EpisodeResponse response = episodeRepository.findById(episodeId)
                .map(EpisodeResponse::allEpisodeInfo)
                .orElseThrow(() -> new WebtoonException(ErrorCode.NO_RESULT));

        // 4. 접근 이력 저장/업데이트
        UserEpisodeAccess access = userEpisodeAccessRepository.findByUserIdAndEpisodeId(userId, episodeId)
                .orElse(null);

        if (access == null) {
            userEpisodeAccessRepository.save(UserEpisodeAccess.createFirstAccess(userId, episodeId));
        } else {
            access.updateAccess();
        }

        return response;
    }

    public void purchaseEpisode(Long userId, Long episodeId) {
        // 1. 사용자 유효성 체크
        userRepository.findById(userId)
                .orElseThrow(() -> new WebtoonException(ErrorCode.INVALID_USER));

        // 2. 에피소드 조회
        Episode episode = episodeRepository.findById(episodeId)
                .orElseThrow(() -> new WebtoonException(ErrorCode.NO_RESULT));

        // 3. 구매 이력 확인 (비관적락 없이 조회)
        boolean exists = purchaseRepository.findByUserIdAndEpisodeId(userId, episodeId).isPresent();

        if (!exists) {
            // 3-1. 구매 이력이 없는 경우 구매 대기 등록 (별도 트랜잭션)
            try {
                log.info("========== 구매 신청");
                purchaseService.saveWaiting(userId, episodeId, episode.getPrice());
            } catch (DataIntegrityViolationException e) {
                // 동시 요청으로 UK 제약조건 위반 시 이미 구매된 것으로 처리
                log.warn("중복 구매 요청");
                throw new WebtoonException(ErrorCode.ALREADY_REQUEST_ERROR);
            }
        } else {
            log.info("========== 구매 신청 중");
        }

        // 4. 결제 완료 처리 (별도 트랜잭션에서 비관적 락 + 상태 체크 + UPDATE)
        purchaseService.completePayment(userId, episodeId);
    }
}
