package org.webtoon.domain.user;

import java.util.Arrays;

public enum UserStatus {

    ACTIVE( "A",  "활성"),
    BLOCKED("B", "비활성"),
    EXPIRE( "E",  "해지");

    private final String code;
    private final String description;

    UserStatus(String code, String description) {
        this.code = code;
        this.description = description;
    }

    public String getCode() {
        return code;
    }

    public String getDescription() {
        return description;
    }

    public static UserStatus fromCode(String code) {
        return Arrays.stream(values())
                .filter(v -> v.code.equals(code))
                .findFirst()
                .orElseThrow(() ->
                        new IllegalArgumentException("Invalid UserStatus code: " + code)
                );
    }
}
