package org.webtoon.domain.purchase;

import java.util.Arrays;

public enum PurchaseStatus {

    WAITING  ("W", "대기"),
    COMPLETED("C", "완료"),
    FAILED   ("F", "실패"),
    CANCELED ("X", "취소");

    private final String code;
    private final String description;

    PurchaseStatus(String code, String description) {
        this.code = code;
        this.description = description;
    }

    public String getCode() {
        return code;
    }

    public String getDescription() {
        return description;
    }

    public static PurchaseStatus fromCode(String code) {
        return Arrays.stream(values())
                .filter(v -> v.code.equals(code))
                .findFirst()
                .orElseThrow(() ->
                        new IllegalArgumentException("Invalid PurchaseStatus code: " + code)
                );
    }
}
