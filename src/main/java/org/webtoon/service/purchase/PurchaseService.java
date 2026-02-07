package org.webtoon.service.purchase;

import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;
import org.webtoon.domain.purchase.PurchaseStatus;
import org.webtoon.domain.purchase.UserPurchaseHist;
import org.webtoon.exception.ErrorCode;
import org.webtoon.exception.WebtoonException;
import org.webtoon.repository.purchase.PurchaseRepository;

@Slf4j
@Service
public class PurchaseService {

    private final PurchaseRepository purchaseRepository;

    public PurchaseService(PurchaseRepository purchaseRepository) {
        this.purchaseRepository = purchaseRepository;
    }

    /** 구매 대기(W) 이력 등록 - 별도 트랜잭션으로 커밋 */
    @Transactional(propagation = Propagation.REQUIRES_NEW)
    public void saveWaiting(Long userId, Long episodeId, Integer amount) {
        UserPurchaseHist newPurchase = UserPurchaseHist.createWaiting(userId, episodeId, amount);
        purchaseRepository.save(newPurchase);
    }

    /** 결제 완료 처리 - 별도 트랜잭션으로 커밋 */
    @Transactional(propagation = Propagation.REQUIRES_NEW)
    public void completePayment(Long userId, Long episodeId) {
        UserPurchaseHist purchase = purchaseRepository
                .findForUpdateByUserIdAndEpisodeId(userId, episodeId)
                .orElseThrow(() -> new IllegalStateException("구매 요청 이력이 존재하지 않습니다."));

        if (PurchaseStatus.COMPLETED.getCode().equals(purchase.getPurchaseStatus())) { // 이미 구매 이력이 있는 경우
            throw new WebtoonException(ErrorCode.ALREADY_PURCHASE_ERROR);
        }

        try {
            log.info("========== [{}] {} 구매", purchase.getUserId(), purchase.getEpisodeId());
            // throw new WebtoonException(ErrorCode.PAYMENT_ERROR);
            purchase.setPurchaseStatus(PurchaseStatus.COMPLETED.getCode());
        } catch (Exception e) {
            log.warn("========== [{}] {} 구매 실패", purchase.getUserId(), purchase.getEpisodeId());
            purchase.setPurchaseStatus(PurchaseStatus.FAILED.getCode());
             log.info(e.getMessage());
            //throw new WebtoonException(ErrorCode.PAYMENT_ERROR);
        }
    }
}
