# 우리동네 민원창구

> 주민이 민원을 신청하고, 담당 공무원(관리자)이 접수·처리하는 **공공기관형 민원 처리 포털**
> 전자정부 표준프레임워크 4.2 · Spring MVC · MyBatis · JSP · MariaDB · AWS

- **개발 기간** : 2026.12 ~ 2027.01 (1인 개인 프로젝트) <!-- 실제 기간으로 수정 -->
- **배포 주소** : http://(EC2 주소)/main.do <!-- 배포 후 수정 -->
- **핵심 키워드** : 권한 분리 · 상태 흐름 + 처리 이력(트랜잭션) · 첨부파일 공통 모듈 · 공통코드 · 통계/엑셀 · 개인정보 마스킹 · 시큐어코딩 · 유지보수 시뮬레이션

---

## 1. 기술 스택

| 구분 | 기술 |
|---|---|
| Framework | 전자정부 표준프레임워크 실행환경 4.2.0 (Spring 5.3, `EgovAbstractServiceImpl`, `@Mapper`, `PaginationInfo`) |
| Language | Java 11 (JDK 8 문법 수준), JSP + JSTL, jQuery 3.7 |
| Persistence | MyBatis 3.5, MariaDB 10.x (운영) / H2 MariaDB 호환 모드 (로컬·테스트) |
| WAS | Apache Tomcat 9 |
| Library | Apache POI 5 (엑셀), Chart.js 4 (통계), spring-security-crypto (BCrypt), Log4j2 |
| Test | JUnit 4, Spring Test (MockMvc), 셸 기반 통합 시나리오 테스트 |
| Infra | AWS EC2 + RDS(MariaDB), GitHub Actions (CI) |

## 2. 아키텍처

```mermaid
flowchart LR
    U[사용자 / 관리자<br/>브라우저] -->|HTTP| EC2
    subgraph AWS
      subgraph EC2[EC2 · Tomcat 9]
        F[Filter<br/>인코딩 · 보안헤더] --> I[Interceptor<br/>CSRF · 로그인 · 관리자]
        I --> C[Controller] --> S[Service<br/>@Transactional] --> M[Mapper<br/>MyBatis XML]
        S --> FS[(첨부파일<br/>웹루트 밖 저장)]
      end
      M -->|3306, 보안그룹 제한| RDS[(RDS MariaDB<br/>퍼블릭 차단)]
    end
```

패키지 구조 (`egovframework.cmpl`)
```
cmm        공통 : 인터셉터(CSRF/인증/관리자), 예외처리, 마스킹·IP·다운로드 유틸, 페이징 렌더러
user       회원가입 · 로그인(5회 잠금) · 마이페이지 · 회원관리 · 접속로그
notice     공지사항 CRUD · 검색 · 페이징
complaint  민원 신청 · 내 민원 · 관리자 처리(상태 흐름 + 이력) · 엑셀
file       첨부파일 공통 모듈 (공지/민원 공용)
code       공통코드 관리
stat       민원 통계
 └ 각 모듈 : web(Controller) / service(VO, 인터페이스) / service.impl(ServiceImpl, Mapper)
```

## 3. 실행 방법

**로컬 (설치 없이 바로)** — H2 내장 DB 로 실행되며 서버를 켤 때마다 초기 데이터가 들어갑니다.
```bash
mvn clean package                       # 빌드 + JUnit 41건
cp target/minwon.war $CATALINA_HOME/webapps/
$CATALINA_HOME/bin/catalina.sh run      # http://localhost:8080/minwon/main.do
```
Eclipse(eGovFrame 개발환경)에서는 `File > Import > Existing Maven Projects` 후 Tomcat 9 서버에 추가해 실행합니다.

**MariaDB 사용** — `db/00_create_db.sql` → `src/main/resources/db/mariadb/schema.sql` → `src/main/resources/db/data.sql` 실행 후
```bash
CATALINA_OPTS="-Dspring.profiles.active=mariadb -DGlobals.DB.Url=jdbc:mariadb://localhost:3306/minwon -DGlobals.DB.UserName=minwon -DGlobals.DB.Password=****" catalina.sh run
```

**시연 계정** (시드 데이터, 배포 후 반드시 변경)

| 구분 | 아이디 | 비밀번호 |
|---|---|---|
| 관리자 | admin | admin1234! |
| 사용자 | user1 ~ user5 | user1234! |

## 4. 주요 기능

| 사용자 | 관리자 |
|---|---|
| 회원가입(아이디 중복확인, 비밀번호 정책) / 로그인 | 민원 목록 (상태·유형·기간·키워드 검색, 정렬, 신청자 마스킹) |
| 공지사항 조회 (검색·페이징·첨부) | 민원 처리 : 다음 단계만 선택 가능, 완료=답변 필수, 반려=사유 필수 |
| 민원 신청 (유형=공통코드, 첨부 3개) | 처리 이력 타임라인, 동시 처리 충돌 방지 |
| 내 민원 조회 + 처리 이력, 신청 상태에서 취소 | 공지 등록·수정·삭제(논리삭제), 첨부 관리 |
| 마이페이지 (연락처 수정, 비밀번호 변경) | 회원관리(마스킹, 잠금 해제), 접속 로그 |
| | 공통코드 관리, 민원 통계(차트·평균 처리기간), 엑셀 다운로드 |

<!-- 스크린샷/GIF : docs/images/ 에 캡처 후 아래에 추가
![메인](docs/images/main.png) ![민원처리](docs/images/admin-complaint.png) ![통계](docs/images/stat.png)
-->

### 민원 상태 흐름
```mermaid
stateDiagram-v2
    [*] --> 신청: 민원인 신청
    신청 --> 접수
    접수 --> 처리중
    처리중 --> 완료: 답변 필수
    신청 --> 반려: 사유 필수
    접수 --> 반려
    처리중 --> 반려
    신청 --> [*]: 민원인 취소
    완료 --> [*]
    반려 --> [*]
```
상태가 바뀔 때마다 `TB_COMPLAINT_HIST` 에 이력이 쌓이며, **상태 변경과 이력 저장은 하나의 트랜잭션**입니다.

## 5. ERD
→ [docs/03_ERD.md](docs/03_ERD.md) (테이블 8개, 공통 컬럼 `REG_ID/REG_DT/MOD_ID/MOD_DT`, 논리삭제 `DEL_YN`)

## 6. 시큐어코딩 적용

| 취약점 | 대응 |
|---|---|
| SQL Injection | `#{}` 바인딩만 사용, 정렬 `${}` 는 서버 화이트리스트 키 방식 |
| XSS | 출력 시 `<c:out>`/`fn:escapeXml`, 본문은 "이스케이프 → 줄바꿈 치환" 순서 |
| CSRF | 세션 토큰 + 모든 POST 검증 (`CsrfInterceptor`), 로그아웃도 POST |
| 파일 업로드 | 확장자 화이트리스트, 용량·개수 제한, UUID 저장명, 웹 루트 밖 저장 |
| 경로 조작 | 다운로드는 파일 ID 로만 조회 + 저장 폴더 이탈 검사 |
| 인증/인가 | 인터셉터로 로그인·관리자 통제, **남의 민원 번호 직접 입력(IDOR) 차단** |
| 비밀번호 | BCrypt, 5회 실패 잠금, 계정 존재 여부 비노출, 로그인 시 세션 재발급 |
| 개인정보 | 목록·엑셀 마스킹 (`홍*동`, `010-****-5678`, `ho**@naver.com`) |
| 오류 노출 | 공통 에러 페이지, 스택트레이스는 서버 로그에만 |

전체 점검표(24개 항목, 검증 근거 포함) → [docs/06_시큐어코딩_점검표.md](docs/06_시큐어코딩_점검표.md)

## 7. 테스트

| 종류 | 건수 | 결과 | 내용 |
|---|---|---|---|
| JUnit (`mvn test`) | 41 | 전체 통과 | 마스킹, 상태 전이, 트랜잭션 롤백, 5회 잠금, 파일 검증, MockMvc 인터셉터 |
| 통합 시나리오 (`scripts/smoke-test.sh`) | 23 | 전체 통과 | 잠금, 권한, IDOR, CSRF, .jsp 업로드, 한글 파일명, 상태 규칙, SQLi, XSS, 에러 화면, 엑셀, 접속 로그 |

테스트 결과서 → [docs/05_테스트결과서.xlsx](docs/05_테스트결과서.xlsx)

## 8. 유지보수 이력
완성 후 운영 중이라고 가정하고 요청 5건을 GitHub Issue 로 처리 → [docs/08_유지보수_시뮬레이션.md](docs/08_유지보수_시뮬레이션.md)

| Issue | 유형 | 내용 | 결과 |
|---|---|---|---|
| #1 | 장애 | 첨부 한글 파일명 깨짐 | <!-- Issue 링크 --> |
| #2 | 기능개선 | 처리기간(일수) 표시 | |
| #3 | 성능 | 1만 건 이상 목록 지연 → 인덱스 | 000ms → 00ms |
| #4 | 보안 | 공지 상세 XSS | |
| #5 | 요청 | 엑셀에 검색조건 반영 | |

## 9. 트러블슈팅

**① 로그인 5회 실패 잠금이 동작하지 않음**
- 문제 : 비밀번호를 계속 틀려도 `LOGIN_FAIL_CNT` 가 올라가지 않음
- 원인 : `login()` 전체가 `@Transactional` 인데 실패 시 `BizException`(RuntimeException)을 던져서, 바로 앞의 "실패 횟수 +1"과 실패 로그까지 롤백됨
- 해결 : `@Transactional(noRollbackFor = BizException.class)` — 업무 예외여도 실패 기록은 커밋
- 검증 : `UserServiceImplTest` 가 1~5회 각각 DB 값을 확인. `noRollbackFor` 를 지우면 이 테스트가 실패

**② WAR 배포 시 `ClassNotFoundException: org.apache.logging.log4j.util.Lazy`**
- 원인 : 표준프레임워크(`fdl.logging`)가 가져오는 `log4j-api 2.21.1` 과 직접 추가한 `log4j-core 2.23.1` 버전 불일치
- 해결 : `mvn dependency:tree` 로 전이 의존성을 확인하고 Log4j2 버전을 2.21.1 로 맞춤
- 배운 점 : 프레임워크가 이미 가져오는 라이브러리는 버전을 맞춰야 한다 (Spring 도 `spring-test` 버전을 프레임워크와 동일하게)

**③ 공통코드 관리 표에서 수정 버튼을 눌러도 값이 전송되지 않음 (코드 리뷰 중 발견)**
- 원인 : `<tr>` 안에 `<form>` 을 넣으면 HTML 규칙 위반이라 브라우저가 form 을 표 밖으로 옮겨 버림 → 입력칸이 form 에 속하지 않음
- 해결 : 입력칸에 `form="폼ID"` 속성을 지정해 표 구조를 유지하면서 폼과 연결

> 알아두면 좋은 MyBatis 함정 : `<if test="lockYn == 'Y'">` 는 `'Y'` 가 문자(char)로 해석되어 비교가 실패한다 → `'Y'.toString()` 사용 (`User_SQL.xml`)

## 10. 산출물
| 문서 | 파일 |
|---|---|
| 요구사항 정의서 (추적표) | [docs/01_요구사항정의서.xlsx](docs/01_요구사항정의서.xlsx) |
| 메뉴 구조도 · 화면 목록 | [docs/02_메뉴구조도_화면목록.md](docs/02_메뉴구조도_화면목록.md) |
| ERD | [docs/03_ERD.md](docs/03_ERD.md) |
| 테이블 정의서 | [docs/04_테이블정의서.xlsx](docs/04_테이블정의서.xlsx) |
| 테스트 결과서 | [docs/05_테스트결과서.xlsx](docs/05_테스트결과서.xlsx) |
| 시큐어코딩 점검표 | [docs/06_시큐어코딩_점검표.md](docs/06_시큐어코딩_점검표.md) |
| AWS 배포 가이드 | [docs/07_AWS_배포가이드.md](docs/07_AWS_배포가이드.md) |
| 유지보수 시뮬레이션 | [docs/08_유지보수_시뮬레이션.md](docs/08_유지보수_시뮬레이션.md) |
| 면접 예상 질문 | [docs/09_면접_예상질문.md](docs/09_면접_예상질문.md) |
