package org.webtoon.domain.purchase;

import jakarta.persistence.*;
import lombok.AccessLevel;
import lombok.Data;
import lombok.Getter;
import lombok.NoArgsConstructor;
import org.webtoon.domain.common.BaseTimeEntity;

import java.time.LocalDateTime;

@Entity
@Data
@NoArgsConstructor(access = AccessLevel.PROTECTED)
@Table(
        name = "USER_PURCHASE_HIST"
        , uniqueConstraints = {
                    @UniqueConstraint(name = "UK_USER_PURCHASE_HIST", columnNames = {"USER_ID", "EPISODE_ID"})
          }
        , indexes = {
                    @Index(name = "IDX_USER_PURCHASE_HIST_001", columnList = "USER_ID, PURCHASE_DTTM")
          }
)
public class UserPurchaseHist extends BaseTimeEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "USER_PURCHASE_ID")
    private Long userPurchaseId;

    @Column(name = "USER_ID", nullable = false, updatable = false)
    private Long userId;

    @Column(name = "EPISODE_ID", nullable = false, updatable = false)
    private Long episodeId;

    @Column(name = "AMOUNT", nullable = false)
    private Integer amount;

    @Column(name = "PURCHASE_STATUS", nullable = false, length = 1, columnDefinition = "CHAR")
    private String purchaseStatus;

    @Column(name = "PURCHASE_DTTM", nullable = false)
    private LocalDateTime purchaseDttm;

    public static UserPurchaseHist createWaiting(Long userId, Long episodeId, Integer amount) {
        UserPurchaseHist hist = new UserPurchaseHist();
        hist.userId         = userId;
        hist.episodeId      = episodeId;
        hist.amount         = amount;
        hist.purchaseStatus = PurchaseStatus.WAITING.getCode();
        hist.purchaseDttm   = LocalDateTime.now();
        return hist;
    }
}
