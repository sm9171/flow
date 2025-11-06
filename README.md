# 파일 확장자 차단 시스템

파일 첨부 시 차단할 확장자를 관리하는 웹 애플리케이션입니다.

## 주요 기능

### 1. 고정 확장자 관리
- 7개의 기본 차단 확장자 제공: `bat`, `cmd`, `com`, `cpl`, `exe`, `scr`, `js`
- 체크박스를 통한 차단 상태 토글
- 차단된 확장자는 빨간색으로 표시

### 2. 커스텀 확장자 관리
- 사용자 정의 확장자 추가 (최대 200개)
- 각 확장자 옆 X 버튼으로 즉시 삭제
- 현재 개수 실시간 표시 (예: "3/200")
- 입력 유효성 검증:
  - 영문자와 숫자만 허용
  - 최대 20자
  - 중복 방지

### 3. 데이터 관리
- H2 데이터베이스 사용 (개발: 인메모리, 프로덕션: 파일)
- Flyway 마이그레이션을 통한 스키마 및 초기 데이터 자동 관리
- 대소문자 구분 없음 (소문자로 자동 변환)

## 기술 스택

- **Java**: 21
- **Spring Boot**: 3.5.7
- **Database**: H2 (In-Memory / File)
- **ORM**: Spring Data JPA
- **Migration**: Flyway
- **Template Engine**: Thymeleaf
- **Documentation**: Spring REST Docs
- **Build Tool**: Gradle
- **Deployment**: Docker, Render

## 프로젝트 구조

```
flow/
├── src/
│   ├── main/
│   │   ├── java/org/example/flow/
│   │   │   ├── controller/
│   │   │   │   └── ExtensionController.java    # REST API 컨트롤러
│   │   │   ├── domain/
│   │   │   │   ├── FixedExtension.java         # 고정 확장자 엔티티
│   │   │   │   └── CustomExtension.java        # 커스텀 확장자 엔티티
│   │   │   ├── dto/
│   │   │   │   ├── ExtensionResponse.java      # 확장자 응답 DTO
│   │   │   │   ├── ExtensionListResponse.java  # 목록 응답 DTO
│   │   │   │   └── CustomExtensionRequest.java # 추가 요청 DTO
│   │   │   ├── exception/
│   │   │   │   └── ExtensionException.java     # 커스텀 예외
│   │   │   ├── repository/
│   │   │   │   ├── FixedExtensionRepository.java
│   │   │   │   └── CustomExtensionRepository.java
│   │   │   ├── service/
│   │   │   │   └── ExtensionService.java       # 비즈니스 로직
│   │   │   └── FlowApplication.java            # 메인 애플리케이션
│   │   └── resources/
│   │       ├── application.yml                  # 개발 환경 설정
│   │       ├── application-prod.yml             # 프로덕션 환경 설정
│   │       ├── db/migration/                    # Flyway 마이그레이션
│   │       │   ├── V1__Create_tables.sql
│   │       │   └── V2__Insert_initial_data.sql
│   │       ├── static/docs/                     # API 문서 (빌드 후 생성)
│   │       │   └── index.html
│   │       └── templates/
│   │           └── index.html                   # 메인 페이지
│   ├── test/
│   │   └── java/org/example/flow/
│   │       └── controller/
│   │           └── ExtensionControllerTest.java # REST Docs 테스트
│   └── docs/
│       └── asciidoc/
│           └── index.adoc                       # API 문서 소스
├── Dockerfile                                    # Docker 이미지 빌드
├── .dockerignore                                 # Docker 빌드 제외 파일
├── render.yaml                                   # Render 배포 설정
├── build.gradle                                  # 빌드 설정
└── README.md
```

## 데이터베이스 ERD

```mermaid
erDiagram
    FIXED_EXTENSIONS {
        bigint id PK "기본키"
        varchar(10) extension_name UK "확장자 이름"
        boolean is_blocked "차단 여부"
        timestamp created_at "생성 시간"
        timestamp updated_at "수정 시간"
    }

    CUSTOM_EXTENSIONS {
        bigint id PK "기본키"
        varchar(20) extension_name UK "확장자 이름"
        timestamp created_at "생성 시간"
    }
```

### 테이블 설명

#### 1. fixed_extensions (고정 확장자)
| 컬럼명 | 타입 | 제약조건 | 설명 |
|--------|------|----------|------|
| id | BIGINT | PK, AUTO_INCREMENT | 기본키 |
| extension_name | VARCHAR(10) | UNIQUE, NOT NULL | 확장자 이름 |
| is_blocked | BOOLEAN | NOT NULL, DEFAULT false | 차단 여부 |
| created_at | TIMESTAMP | NOT NULL | 생성 시간 |
| updated_at | TIMESTAMP | NOT NULL | 수정 시간 |

#### 2. custom_extensions (커스텀 확장자)
| 컬럼명 | 타입 | 제약조건 | 설명 |
|--------|------|----------|------|
| id | BIGINT | PK, AUTO_INCREMENT | 기본키 |
| extension_name | VARCHAR(20) | UNIQUE, NOT NULL | 확장자 이름 |
| created_at | TIMESTAMP | NOT NULL | 생성 시간 |

## API 엔드포인트

### 1. 메인 페이지
```
GET /
```
- 확장자 관리 페이지 렌더링

### 2. 고정 확장자 토글
```
POST /api/extensions/fixed/{id}/toggle
```
- 고정 확장자의 차단 상태를 토글합니다.
- **Path Parameter**: `id` - 고정 확장자 ID
- **Response**:
  ```json
  {
    "success": true,
    "message": "차단 상태가 변경되었습니다"
  }
  ```

### 3. 커스텀 확장자 추가
```
POST /api/extensions/custom
Content-Type: application/json
```
- 새로운 커스텀 확장자를 추가합니다.
- **Request Body**:
  ```json
  {
    "extensionName": "zip"
  }
  ```
- **Response**:
  ```json
  {
    "success": true,
    "message": "확장자가 추가되었습니다",
    "data": {
      "id": 1,
      "extensionName": "zip",
      "isBlocked": true,
      "type": "CUSTOM"
    }
  }
  ```

### 4. 커스텀 확장자 삭제
```
DELETE /api/extensions/custom/{id}
```
- 커스텀 확장자를 삭제합니다.
- **Path Parameter**: `id` - 커스텀 확장자 ID
- **Response**:
  ```json
  {
    "success": true,
    "message": "확장자가 삭제되었습니다"
  }
  ```

## 실행 방법

### 1. 필수 요구사항
- Java 21 이상
- Gradle 8.x 이상

### 2. 프로젝트 클론 (선택사항)
```bash
git clone <repository-url>
cd flow
```

### 3. 빌드
```bash
# Windows
gradlew clean build

# Linux/Mac
./gradlew clean build
```

### 4. 실행
```bash
# Windows
gradlew bootRun

# Linux/Mac
./gradlew bootRun
```

또는 빌드된 JAR 파일 실행:
```bash
java -jar build/libs/flow-0.0.1-SNAPSHOT.jar
```

### 5. 접속

#### 메인 애플리케이션
- **URL**: http://localhost:8080
- 파일 확장자 관리 페이지에 접속

#### H2 데이터베이스 콘솔
- **URL**: http://localhost:8080/h2-console
- **JDBC URL**: `jdbc:h2:mem:testdb`
- **Username**: `sa`
- **Password**: (비어있음)

#### REST API 문서
- **URL**: http://localhost:8080/docs/index.html
- Spring REST Docs로 생성된 API 문서
- 빌드 후 접속 가능

## 테스트

### 전체 테스트 실행
```bash
# Windows
gradlew test

# Linux/Mac
./gradlew test
```

### REST Docs 문서 생성
```bash
# Windows
gradlew asciidoctor

# Linux/Mac
./gradlew asciidoctor
```

생성된 문서는 `build/docs/asciidoc/index.html`에서 확인할 수 있습니다.

## 주요 비즈니스 로직

### 1. 확장자 추가 시 검증
- 최대 개수 체크 (200개)
- 고정 확장자 중복 확인
- 커스텀 확장자 중복 확인
- 입력 형식 유효성 검증 (영문자, 숫자만)

### 2. 데이터베이스 마이그레이션
- Flyway를 사용한 스키마 버전 관리
- V1: 테이블 생성 (fixed_extensions, custom_extensions)
- V2: 고정 확장자 7개 초기 데이터 삽입
- 애플리케이션 시작 시 자동 마이그레이션 실행

### 3. 트랜잭션 관리
- `@Transactional(readOnly = true)` - 조회 메서드 최적화
- `@Transactional` - 변경 메서드에 트랜잭션 적용

### 4. 로깅
- Slf4j를 사용한 주요 작업 로깅
- 확장자 추가/삭제/토글 시 로그 기록
- SQL 쿼리 로깅 (개발 환경)

## 설계 원칙

### 1. 책임 주도 설계
- **Controller**: HTTP 요청/응답 처리
- **Service**: 비즈니스 로직 처리
- **Repository**: 데이터 접근
- **Domain**: 도메인 모델 및 비즈니스 규칙

### 2. 불변성
- Entity의 생성자는 `protected`로 제한
- Builder 패턴 사용
- 필요한 경우에만 상태 변경 메서드 제공

### 3. 예외 처리
- 커스텀 예외 `ExtensionException` 사용
- 컨트롤러에서 전역 예외 핸들러 제공
- 사용자 친화적인 오류 메시지

## 개발 환경 설정

### application.yml 주요 설정
```yaml
spring:
  datasource:
    url: jdbc:h2:mem:testdb
    driver-class-name: org.h2.Driver
    username: sa
    password:

  h2:
    console:
      enabled: true
      path: /h2-console

  jpa:
    hibernate:
      ddl-auto: none  # Flyway가 스키마 관리
    show-sql: true

  flyway:
    enabled: true
    baseline-on-migrate: true
    locations: classpath:db/migration

server:
  port: ${PORT:8082}  # 환경변수 지원
```

## 배포

### Render 클라우드 배포

이 프로젝트는 Render 플랫폼에 배포할 수 있도록 설정되어 있습니다.

#### 배포 파일
- `Dockerfile`: Docker 이미지 빌드 설정
- `render.yaml`: Render 웹 서비스 설정
- `application-prod.yml`: 프로덕션 환경 설정

#### 배포 방법
1. GitHub 리포지토리에 코드 푸시
2. Render 대시보드에서 "New Web Service" 생성
3. GitHub 리포지토리 연결
4. Runtime: Docker 선택
5. 자동 배포 시작

자세한 배포 가이드는 [DEPLOYMENT.md](DEPLOYMENT.md) 문서를 참조하세요.

#### 프로덕션 환경
- H2 파일 모드로 데이터 영구 저장
- 로깅 레벨 최적화 (INFO)
- Thymeleaf 캐시 활성화
- PORT 환경변수로 동적 포트 설정

## 라이센스

This project is licensed under the MIT License.

## 문의

프로젝트 관련 문의사항이 있으시면 이슈를 등록해주세요.
