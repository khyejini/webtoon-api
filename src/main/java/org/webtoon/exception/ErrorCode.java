package org.webtoon.exception;

import lombok.Getter;

@Getter
public enum ErrorCode {
    ALREADY_PURCHASE_ERROR("E100", "이미 구매한 에피소드입니다.")
    , NOT_PURCHASE_ERROR("E101", "구매하지 않은 에피소드입니다.")
    , ALREADY_REQUEST_ERROR("E100", "중복된 요청 입니다.")
    , INTERNAL_ERROR("E500", "서버 내부 오류가 발생했습니다.")
    , PAYMENT_ERROR("E501", "결제 중 오류가 발생했습니다.")
    , INVALID_PARAMETER("E997", "잘못된 요청 값입니다.")
    , INVALID_USER("E998", "사용자 ID가 유효하지 않습니다.")
    , NO_RESULT("E999", "결과 값이 없습니다.");

    private final String code;
    private final String message;

    ErrorCode(String code, String message) {
        this.code = code;
        this.message = message;
    }
}
