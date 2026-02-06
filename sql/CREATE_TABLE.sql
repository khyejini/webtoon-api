
/* =========================================
 * 1) USER
 * - 사용자 가입 정보 테이블
 * ========================================= */
CREATE TABLE webtoon.`USER` (
                                USER_ID       BIGINT UNSIGNED NOT NULL AUTO_INCREMENT    COMMENT '사용자 식별자',
                                LOGIN_ID      VARCHAR(15) NOT NULL                       COMMENT '사용자 로그인 ID',
                                USER_NAME     VARCHAR(50) NOT NULL                       COMMENT '사용자명(닉네임 등)',
                                STATUS        VARCHAR(20) NOT NULL DEFAULT 'ACTIVE'      COMMENT 'ACTIVE, BLOCKED, EXPIRE',
                                REG_DTTM      DATETIME    NULL DEFAULT CURRENT_TIMESTAMP COMMENT '가입 일시',
                                EXP_DTTM      DATETIME    NULL                           COMMENT '탈퇴 일시',
                                MOD_DTTM      DATETIME    NULL                           COMMENT '최종 수정 일시',

                                PRIMARY KEY (USER_ID),
                                UNIQUE KEY UK_USER (LOGIN_ID)
) ENGINE=InnoDB
    COMMENT='사용자 정보';

/* =========================================
 * 1) EPISODE
 * - 웹툰 에피소드 정보
 * ========================================= */
CREATE TABLE webtoon.EPISODE (
                                 EPISODE_ID    BIGINT UNSIGNED NOT NULL AUTO_INCREMENT            COMMENT '에피소드 ID',
                                 TOON_ID       BIGINT UNSIGNED NOT NULL                           COMMENT '웹툰 ID',
                                 EPISODE_NO    INT    UNSIGNED NOT NULL                           COMMENT '에피소드 회차',
                                 EPISODE_TITLE VARCHAR(200)    NOT NULL                           COMMENT '회차 제목',
                                 PRICE         INT    UNSIGNED NOT NULL DEFAULT 0                 COMMENT '회차 가격',
                                 OPEN_YN       CHAR(1)         NOT NULL DEFAULT 'Y'               COMMENT '공개 여부(Y/N)',
                                 REG_DTTM      DATETIME        NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '등록 일시',
                                 MOD_DTTM      DATETIME        NULL                               COMMENT '최종 수정 일시',

                                 PRIMARY KEY (EPISODE_ID),
                                 UNIQUE KEY UK_EPISODE (TOON_ID, EPISODE_NO)
) ENGINE=InnoDB
    COMMENT='웹툰 에피소드 정보';


/* =========================================
 * 1) USER_PURCHASE_HIST
 * - 사용자 에피소드 구매 이력
 * ========================================= */
CREATE TABLE webtoon.USER_PURCHASE_HIST (
                                            USER_PURCHASE_ID BIGINT UNSIGNED NOT NULL AUTO_INCREMENT            COMMENT '구매 PK',
                                            USER_ID          BIGINT UNSIGNED NOT NULL                           COMMENT '구매자 USER_ID',
                                            EPISODE_ID       BIGINT UNSIGNED NOT NULL                           COMMENT '구매한 EPISODE_ID',
                                            AMOUNT           INT UNSIGNED    NOT NULL DEFAULT 0                 COMMENT '결제 금액',
                                            PURCHASE_STATUS  VARCHAR(20)     NOT NULL                           COMMENT 'W: 대기, C:완료, F:실패, X: 취소',
                                            PURCHASE_DTTM    DATETIME        NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '구매 일시',
                                            REG_DTTM         DATETIME        NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '등록 일시',
                                            MOD_DTTM         DATETIME        NULL                               COMMENT '최종 수정 일시',
                                            PRIMARY KEY (USER_PURCHASE_ID),
                                            UNIQUE KEY UK_USER_PURCHASE_HIST (USER_ID, EPISODE_ID),
                                            KEY IDX_USER_PURCHASE_HIST_001 (USER_ID, PURCHASE_DTTM)
) ENGINE=InnoDB
    COMMENT='사용자 구매 이력';


/* =========================================
 * 1) USER_EPISODE_ACCESS
 * - 사용자 에피소드 접근 정보(접근시 생성)
 * ========================================= */
CREATE TABLE webtoon.USER_EPISODE_ACCESS (
                                             USER_EPISODE_ACCESS_ID BIGINT UNSIGNED NOT NULL AUTO_INCREMENT             COMMENT '열람 PK',
                                             USER_ID                BIGINT UNSIGNED NOT NULL                            COMMENT 'USER_ID',
                                             EPISODE_ID             BIGINT UNSIGNED NOT NULL                            COMMENT 'EPISODE_ID',
                                             FIRST_ACCESS_DTTM      DATETIME        NOT NULL DEFAULT CURRENT_TIMESTAMP  COMMENT '최초 열람 일시',
                                             LAST_ACCESS_DTTM       DATETIME        NOT NULL DEFAULT CURRENT_TIMESTAMP  COMMENT '마지막 열람 일시',
                                             ACCESS_COUNT           INT UNSIGNED    NOT NULL DEFAULT 1                  COMMENT '열람 횟수',
                                             REG_DTTM               DATETIME        NOT NULL DEFAULT CURRENT_TIMESTAMP  COMMENT '등록 일시',
                                             MOD_DTTM               DATETIME        NULL                                COMMENT '최종 수정 일시',

                                             PRIMARY KEY (USER_EPISODE_ACCESS_ID),
                                             UNIQUE KEY UK_USER_EPISODE_ACCESS (USER_ID, EPISODE_ID),
                                             KEY IDX_USER_PURCHASE_HIST_001 (USER_ID, LAST_ACCESS_DTTM)
) ENGINE=InnoDB
    COMMENT='사용자 에피소드 접근 정보';
