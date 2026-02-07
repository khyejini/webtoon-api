package org.webtoon.service.episode;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.webtoon.domain.purchase.PurchaseStatus;
import org.webtoon.domain.purchase.UserPurchaseHist;
import org.webtoon.exception.ErrorCode;
import org.webtoon.exception.WebtoonException;
import org.webtoon.repository.purchase.PurchaseRepository;

import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.atomic.AtomicInteger;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

@SpringBootTest
class EpisodeServiceConcurrencyTest {

    @Autowired
    private EpisodeService episodeService;

    @Autowired
    private PurchaseRepository purchaseRepository;

    // 테스트 데이터 (data.sql.txt 기준: USER_ID=1 홍길동, EPISODE_ID=3 3화-첫만남 price=200)
    private static final Long USER_ID = 1L;
    private static final Long EPISODE_ID = 3L;

    @BeforeEach
    void setUp() {
        // 테스트 전 해당 구매 이력 삭제
        purchaseRepository.findByUserIdAndEpisodeId(USER_ID, EPISODE_ID)
                .ifPresent(purchaseRepository::delete);
    }

    @AfterEach
    void tearDown() {
        // 테스트 후 해당 구매 이력 삭제
        purchaseRepository.findByUserIdAndEpisodeId(USER_ID, EPISODE_ID)
                .ifPresent(purchaseRepository::delete);
    }

    @Test
    @DisplayName("정상 구매 - 구매 이력 없는 경우 W 생성 후 C로 완료된다")
    void 정상_구매_테스트() {
        // when
        episodeService.purchaseEpisode(USER_ID, EPISODE_ID);

        // then
        UserPurchaseHist purchase = purchaseRepository
                .findByUserIdAndEpisodeId(USER_ID, EPISODE_ID)
                .orElseThrow();

        assertThat(purchase.getPurchaseStatus()).isEqualTo(PurchaseStatus.COMPLETED.getCode());
        assertThat(purchase.getUserId()).isEqualTo(USER_ID);
        assertThat(purchase.getEpisodeId()).isEqualTo(EPISODE_ID);
    }

    @Test
    @DisplayName("중복 구매 - 이미 구매 완료된 에피소드를 다시 구매하면 ALREADY_PURCHASE_ERROR 발생")
    void 중복_구매_예외_테스트() {
        // given - 먼저 정상 구매
        episodeService.purchaseEpisode(USER_ID, EPISODE_ID);

        // when & then - 동일 에피소드 재구매 시 예외 발생
        assertThatThrownBy(() -> episodeService.purchaseEpisode(USER_ID, EPISODE_ID))
                .isInstanceOf(WebtoonException.class)
                .satisfies(e -> {
                    WebtoonException we = (WebtoonException) e;
                    assertThat(we.getErrorCode()).isEqualTo(ErrorCode.ALREADY_PURCHASE_ERROR);
                });
    }

    @Test
    @DisplayName("동시 구매 - 3개 스레드가 동시에 구매 요청 시 1건만 성공하고 나머지는 실패한다")
    void 동시_구매_중복_방지_테스트() throws InterruptedException {
        // given
        int threadCount = 3;
        ExecutorService executorService = Executors.newFixedThreadPool(threadCount);
        CountDownLatch readyLatch = new CountDownLatch(threadCount); // 모든 스레드 준비 대기
        CountDownLatch startLatch = new CountDownLatch(1);           // 동시 시작 신호
        CountDownLatch doneLatch = new CountDownLatch(threadCount);  // 완료 대기

        AtomicInteger successCount = new AtomicInteger(0);
        AtomicInteger alreadyErrorCount = new AtomicInteger(0);
        AtomicInteger otherErrorCount = new AtomicInteger(0);

        // when - 3개 스레드가 동시에 같은 에피소드 구매 시도
        for (int i = 0; i < threadCount; i++) {
            executorService.submit(() -> {
                try {
                    readyLatch.countDown();  // 준비 완료
                    startLatch.await();      // 시작 신호 대기
                    episodeService.purchaseEpisode(USER_ID, EPISODE_ID);
                    successCount.incrementAndGet();
                } catch (WebtoonException e) {
                    if (ErrorCode.ALREADY_PURCHASE_ERROR.equals(e.getErrorCode())) {
                        alreadyErrorCount.incrementAndGet();
                    } else {
                        otherErrorCount.incrementAndGet();
                    }
                } catch (Exception e) {
                    otherErrorCount.incrementAndGet();
                } finally {
                    doneLatch.countDown();
                }
            });
        }

        readyLatch.await();   // 모든 스레드가 준비될 때까지 대기
        startLatch.countDown(); // 동시 시작
        doneLatch.await();    // 모든 스레드 완료 대기
        executorService.shutdown();

        // then
        System.out.println("성공: " + successCount.get());
        System.out.println("ALREADY_ERROR: " + alreadyErrorCount.get());
        System.out.println("기타 오류: " + otherErrorCount.get());

        // 성공은 정확히 1번
        assertThat(successCount.get()).isEqualTo(1);

        // 나머지는 ALREADY_ERROR 또는 기타 오류 (UK 제약조건 위반 등)
        assertThat(alreadyErrorCount.get() + otherErrorCount.get()).isEqualTo(threadCount - 1);

        // DB에 구매 이력은 1건, 상태는 C
        UserPurchaseHist purchase = purchaseRepository
                .findByUserIdAndEpisodeId(USER_ID, EPISODE_ID)
                .orElseThrow();
        assertThat(purchase.getPurchaseStatus()).isEqualTo(PurchaseStatus.COMPLETED.getCode());
    }

    @Test
    @DisplayName("존재하지 않는 사용자로 구매 시 INVALID_USER 에러 발생")
    void 잘못된_사용자_테스트() {
        assertThatThrownBy(() -> episodeService.purchaseEpisode(9999L, EPISODE_ID))
                .isInstanceOf(WebtoonException.class)
                .satisfies(e -> {
                    WebtoonException we = (WebtoonException) e;
                    assertThat(we.getErrorCode()).isEqualTo(ErrorCode.INVALID_USER);
                });
    }

    @Test
    @DisplayName("존재하지 않는 에피소드 구매 시 NO_RESULT 에러 발생")
    void 잘못된_에피소드_테스트() {
        assertThatThrownBy(() -> episodeService.purchaseEpisode(USER_ID, 9999L))
                .isInstanceOf(WebtoonException.class)
                .satisfies(e -> {
                    WebtoonException we = (WebtoonException) e;
                    assertThat(we.getErrorCode()).isEqualTo(ErrorCode.NO_RESULT);
                });
    }
}
