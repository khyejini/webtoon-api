# Webtoon API

키다리스튜디오/레진엔터테인먼트 백엔드 개발자 (레봄개발부) 기술 과제 개발 소스입니다.

## 기술 스택

- Java 17
- Spring Boot 3.2.2
- Spring Data JPA
- MySQL 8.x
- Springdoc OpenAPI (Swagger UI)
- Gradle 8.10

### 빌드 및 실행

```bash
# 빌드
./gradlew build

# 실행
./gradlew bootRun
```

서버는 `http://localhost:8080` 에서 실행됩니다.

## API 문서

서버 실행 후 아래 URL에서 Swagger UI를 통해 API 문서를 확인할 수 있습니다.

- Swagger UI: http://localhost:8080/swagger-ui.html
- API Docs (JSON): http://localhost:8080/api-docs

## API 엔드포인트

| Method | URL | 설명 |
|--------|-----|------|
| GET | `/api/users/{userId}/episodes/{episodeId}` | 에피소드 조회 (구매 완료 상태만 조회 가능, 접근 이력 저장) |
| POST | `/api/users/{userId}/episodes/{episodeId}/purchase` | 에피소드 구매 |

## 프로젝트 구조

```
src/main/java/org/webtoon/
├── WebtoonApiApplication.java          # 메인 애플리케이션
├── config/
│   ├── JpaConfig.java                  # JPA Auditing 설정
│   └── SwaggerConfig.java             # Swagger 설정
├── controller/
│   └── EpisodeController.java          # 에피소드 API 컨트롤러
├── domain/
│   ├── common/
│   │   └── BaseTimeEntity.java         # 공통 생성/수정 일시 엔티티
│   ├── purchase/
│   │   ├── PurchaseStatus.java         # 구매 상태 Enum (W/C/F/X)
│   │   └── UserPurchaseHist.java       # 사용자 구매 이력 엔티티
│   ├── user/
│   │   ├── User.java                   # 사용자 엔티티
│   │   └── UserStatus.java            # 사용자 상태 Enum (A/B/E)
│   └── webtoon/
│       ├── Episode.java                # 에피소드 엔티티
│       └── UserEpisodeAccess.java     # 사용자 에피소드 접근 엔티티
├── dto/
│   ├── common/
│   │   └── ApiResponse.java           # 공통 API 응답 DTO
│   └── episode/
│       └── EpisodeResponse.java       # 에피소드 응답 DTO
├── exception/
│   ├── ErrorCode.java                  # 에러 코드 Enum
│   ├── GlobalExceptionHandler.java    # 전역 예외 처리
│   └── WebtoonException.java         # 커스텀 예외
├── repository/
│   ├── purchase/
│   │   └── PurchaseRepository.java    # 구매 이력 Repository
│   ├── user/
│   │   └── UserRepository.java        # 사용자 Repository
│   └── webtoon/
│       ├── EpisodeRepository.java     # 에피소드 Repository
│       └── UserEpisodeAccessRepository.java  # 사용자 에피소드 접근 이력 Repository
└── service/
    ├── episode/
    │   └── EpisodeService.java         # 에피소드 서비스 (조회/구매)
    └── purchase/
        └── PurchaseService.java       # 구매 서비스 (트랜잭션 분리)
```

## 에피소드 조회 흐름

```
1. 구매 이력 확인 (PURCHASE_STATUS = 'C'인지 검증)
2. 에피소드 정보 조회
3. 접근 이력 저장/업데이트 (USER_EPISODE_ACCESS)
   ├── 이력 없음 → 신규 INSERT (ACCESS_COUNT = 1)
   └── 이력 있음 → LAST_ACCESS_DTTM, MOD_DTTM = 현재 시간, ACCESS_COUNT + 1
```

## 에피소드 구매 흐름

```
1. 사용자 유효성 체크
2. 에피소드 조회
3. 구매 이력 확인
   ├── 이력 없음 → saveWaiting() (REQUIRES_NEW TX) → W 상태 INSERT
   └── 이력 있음 → 기존 이력으로 진행
4. completePayment() (REQUIRES_NEW TX)
   ├── 비관적 락(FOR UPDATE)으로 조회
   ├── PURCHASE_STATUS = 'C' → ALREADY_PURCHASE_ERROR
   └── PURCHASE_STATUS != 'C' → 'C'로 UPDATE
```

### 중복 결제 방지
- **비관적 락**: `completePayment()`에서 `SELECT ... FOR UPDATE`로 동시 UPDATE 차단
- **UK 제약조건**: `(USER_ID, EPISODE_ID)` 유니크 키로 동시 INSERT 차단
- **트랜잭션 분리**: `REQUIRES_NEW`로 W 이력 INSERT는 결제 실패 시에도 롤백되지 않음

## 테스트

```bash
# 전체 테스트 실행
./gradlew test

# 동시성 테스트만 실행
./gradlew test --tests "org.webtoon.service.episode.EpisodeServiceConcurrencyTest"
```

### 테스트 케이스

| 테스트 | 설명 |
|--------|------|
| 정상 구매 테스트 | W 생성 후 C로 완료 |
| 중복 구매 예외 테스트 | 이미 C인 에피소드 재구매 시 ALREADY_PURCHASE_ERROR |
| 동시 구매 중복 방지 테스트 | 3개 스레드 동시 구매 → 1건만 성공 |
| 잘못된 사용자 테스트 | 없는 userId → INVALID_USER |
| 잘못된 에피소드 테스트 | 없는 episodeId → NO_RESULT |

---

## AI 활용

### 1. 사용한 AI 도구: Claude

사용 이유: 현업에서 AI를 활용하지 않는 개발은 점점 비효율적이 되고 있다고 생각합니다.

최근 IntelliJ IDE내에서 Claude를 직접 사용할 수 있게 되었다는 것을 알고 본 과제를 수행하며 활용해 보았습니다.
IDE에 내장되다보니 프로젝트 전체 구조와 문맥을 학습하고 처리하기 때문에 응답값들이 매우 일관적이어서
기존에 업무에서 주로 활용했던 ChatGPT, Gemini 보다 더 프로젝트를 수행하기에 적합하다고 느꼈습니다.

### 2. 최초 프롬프트

```
SpringBoot를 활용한 API 프로젝트를 만들려고해

■ 프로젝트 명
 - webtoon-api

■ 개발환경
 - JDK 17
 - Mysql 8.0.43 버전 (JPA 사용 예정)

■ 빌드 환경
 - Gradle

intelij에 프로젝트 생성해줘.
```

### 3. AI 결과에 대한 본인 리뷰

초기 프로젝트 셋팅이나 Domain 파일 생성등 간단하지만 사람이 직접하기에 시간이 걸리는 작업들을 진행 할 때
AI를 활용하면 빠르게 초안을 만들 수있어 개발 효율이 높아졌습니다.
뿐만 아니라, API를 개발 후 다양한 테스트 시나리오 코드를 생성하여 개발 품질을 검증 할 수 있었습니다.

다만, AI를 사용하면서 몇가지 한계점도 분명히 느낄 수 있었습니다.

1. 도메인 로직을 충분히 이해하지 못한 상태의 응답
2. 유지보수 관점이 고려되지 않은 구조 제안
3. 성공 케이스 위주의 단순 로직 설계
4. 여러 예상치 못한 장애 발생 상황에 대한 설계가 되지 않음

이에 AI의 결과를 그대로 사용하지 않고, 실무에서 사용한다는 생각을 하며 직접 보완하여 최종적으로 과제를 완료했습니다.

#### 보완 사례 1: 구매 실패 이력 설계

에피소드를 구매할 때, 여러 이유로 결제 중 오류가 발생할 수 있습니다.

단순히 오류가 발생했다고 사용자의 구매 요청에 대한 기록 자체가 사라지면,
사용자는 다시 에피소드를 선택하고 처음부터 결제를 다시 진행해야합니다.

기존 구매 시도에 대한 데이터를 저장하면,
해당 정보를 가지고 바로 재결제 시도가 가능하여 사용자 편의성을 높일 수 있습니다.

뿐만 아니라,
유지보수 시 결제 실패 이력을 분석하여 향후 장애 대응이 가능해집니다.

이러한 판단으로 구매 실패 상태를 저장 할 수 있도록 설계를 보완했습니다.

#### 보완 사례 2: 에러 코드 및 공통 응답 구조 설계

AI는 에러 상황을 단순 Exception 처리하고 종료하는 경향이 있습니다.
하지만 실무에선 같은 오류라도 사용자에게 다르게 안내해야하는 경우가 종종 발생합니다.

이를 보완하기위해,
상황별 세분화된 ERROR 코드를 정의하여 단순 메시지가 아니라 코드 기반으로 에러를 응답하도록 만들었습니다.

또한, code/message/result 형태의 공통 응답 구조를 통해
프론트엔드 개발자나 기획자가 에러 코드를 기준으로 화면 분기나 UX를 설계할 수 있도록 협업을 고려했습니다.

### 4. 결론

이번 과제를 통해 AI는 개발 속도를 높이는 매우 효율적인 도구이지만,
도메인에대한 이해, 장애 대응과 같은 실무적 영역에서는 개발자의 판단이 반드시 필요하다는 점을 한 번 더 느꼈습니다.
본 과제는 AI를 활용하였으나, 최종 구현은 개발자로서 직접 판단하여 보완하는 방식으로 작업 진행했습니다.
