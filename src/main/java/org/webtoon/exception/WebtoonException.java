package org.webtoon.exception;

import lombok.Getter;

@Getter
public class WebtoonException extends RuntimeException {

    private final ErrorCode errorCode;

    public WebtoonException(ErrorCode errorCode) {
        super(errorCode.getMessage());
        this.errorCode = errorCode;
    }

    public WebtoonException(ErrorCode errorCode, String message) {
        super(message);
        this.errorCode = errorCode;
    }
}
