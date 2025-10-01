## 📝 프로젝트 소개

개발된 상품 주문 API 서버입니다.<br>
사용자는 상품 목록을 조회하고, 원하는 상품을 선택하여 주문할 수 있습니다.<br>
특히, 실제 커머스 환경에서 발생할 수 있는 재고 차감 시의 **동시성 문제**를 해결하기 위해 **낙관적 락(Optimistic Locking)** 을 적용하였고,<br>
낙관적락 적용 시 발생할 수 있는 **Race Condition** 문제를 해결하기 위해 **재시도 로직**과 **트랜잭션 분리**를 통해 안정적인 주문 처리를 구현하였습니다.

---

## ✨ 주요 기능

- **Swagger**: `http://localhost:8080/swagger-ui/index.html` (서버 실행 후 접속)
- **상품 목록 조회**: 판매 중인 모든 상품의 정보를 조회합니다.
- **상품 주문**: 여러 종류의 상품을 한 번에 주문하고 총 결제 금액을 계산합니다.
- **데이터 초기화**: 애플리케이션 시작 시 `products.csv` 파일을 통해 초기 상품 데이터를 설정합니다.

---

## 🚀 아키텍처 및 핵심 기술

### 동시성 제어
- **낙관적 락 (Optimistic Locking)**: 재고 차감 시 동시성 문제를 해결하기 위해 JPA의 `@Version` 어노테이션을 활용한 낙관적 락을 적용했습니다.
- **재시도 로직**: 낙관적 락 충돌 시 발생할 수 있는 `ObjectOptimisticLockingFailureException`에 대응하기 위해 `@Retryable` 어노테이션을 활용한 재시도 로직을 구현하여 안정성을 높였습니다.
- **트랜잭션 분리**: 재시도 로직의 효율적인 동작을 위해 비즈니스 로직과 트랜잭션을 분리하여 데드락 발생 가능성을 최소화했습니다.

### AOP (Aspect-Oriented Programming)
- **요청 및 응답 로깅**: `@Aspect`를 활용하여 모든 `@RestController` 메소드의 요청(URI, HTTP Method, 인자, 클라이언트 IP) 및 응답(상태 코드, 응답 데이터)을 상세하게 로깅합니다.
- **트랜잭션 로깅**: `@Transactional`이 적용된 메소드의 호출 정보를 로깅하여 트랜잭션 흐름을 파악할 수 있도록 돕습니다.
- **예외 로깅**: 서비스 및 리포지토리 계층에서 발생하는 예외를 AOP로 가로채어 상세한 로그를 남깁니다.

### 예외 처리
- **글로벌 예외 핸들링**: `@ControllerAdvice`와 `@ExceptionHandler`를 사용하여 애플리케이션 전역에서 발생하는 예외를 중앙 집중식으로 처리합니다.
- **커스텀 예외**: `NotFoundProductException` (상품 없음), `NotEnoughQuantityException` (재고 부족), `PurchaseFail` (구매 실패) 등 비즈니스 로직에 특화된 커스텀 예외를 정의하여 명확한 오류 처리를 제공합니다.
- **유효성 검사**: `@Valid` 어노테이션과 `MethodArgumentNotValidException`을 통해 요청 데이터의 유효성을 검사하고, 상세한 오류 메시지를 반환합니다.

### 데이터 관리
- **JPA Auditing**: `@EnableJpaAuditing`을 통해 엔티티의 생성 및 수정 시간을 자동으로 관리합니다.

---

## 🛠️ 기술 스택
| 구분 | 기술 | 버전    |
| :--- | :--- |:------|
| **Language** | Java | 17    |
| **Framework** | Spring Boot | 3.3.4 |
| **Database** | H2 (In-memory) |       |
| **Build Tool** | Gradle |       |
| **API Docs** | SpringDoc (Swagger UI) | 2.2.0 |
| **Testing** | JUnit 5, Mockito |       |
| **Library** | Lombok, Spring Data JPA, openCSV |       |

---

## 🚀 사전준비

- `Java 17` 설치
- `Gradle` 설치 (또는 IDE 내장 Gradle 사용)

---

## ⚙️ 실행 방법

1.  **프로젝트 클론**:
    ```bash
    git clone [프로젝트_레포지토리_URL]
    cd test-purchase
    ```
2.  **빌드**:
    ```bash
    ./gradlew clean build
    ```
3.  **실행**:
    ```bash
    java -jar build/libs/test-purhcase-0.0.1-SNAPSHOT.jar
    ```
    또는 IDE에서 `TestPurchaseApplication.java`를 실행합니다.

4.  **API 문서 확인**:
    애플리케이션 실행 후 웹 브라우저에서 `http://localhost:8080/swagger-ui/index.html` 에 접속하여 API 문서를 확인할 수 있습니다.