# ERD (논리/물리)

> GitHub 에서는 아래 mermaid 다이어그램이 그림으로 보입니다. 이미지가 필요하면 ERDCloud/dbdiagram.io 에 테이블 정의서(`04_테이블정의서.xlsx`)를 보고 옮겨 그리세요.

```mermaid
erDiagram
    TB_USER ||--o{ TB_COMPLAINT : "신청"
    TB_COMPLAINT ||--o{ TB_COMPLAINT_HIST : "처리이력"
    TB_COMPLAINT ||--o{ TB_FILE : "첨부 (REF_TYPE=COMPLAINT)"
    TB_NOTICE ||--o{ TB_FILE : "첨부 (REF_TYPE=NOTICE)"
    TB_CODE_GROUP ||--o{ TB_CODE : "상세코드"
    TB_USER ||--o{ TB_LOGIN_LOG : "접속기록(논리)"

    TB_USER {
        VARCHAR USER_ID PK
        VARCHAR USER_PW "BCrypt"
        VARCHAR USER_NM
        VARCHAR TEL_NO
        VARCHAR EMAIL
        VARCHAR AUTH_CD "USER/ADMIN"
        INT LOGIN_FAIL_CNT
        CHAR LOCK_YN
        DATETIME LAST_LOGIN_DT
        DATETIME REG_DT
    }
    TB_CODE_GROUP {
        VARCHAR GROUP_CD PK
        VARCHAR GROUP_NM
        CHAR USE_YN
    }
    TB_CODE {
        VARCHAR GROUP_CD PK,FK
        VARCHAR CODE PK
        VARCHAR CODE_NM
        INT SORT_ORD
        CHAR USE_YN
    }
    TB_NOTICE {
        BIGINT NOTICE_ID PK
        VARCHAR TITLE
        TEXT CONTENT
        INT VIEW_CNT
        VARCHAR REG_ID
        DATETIME REG_DT
        CHAR DEL_YN "논리삭제"
    }
    TB_COMPLAINT {
        BIGINT CMPL_ID PK
        VARCHAR USER_ID FK
        VARCHAR CMPL_TYPE_CD "코드 CMPL_TYPE"
        VARCHAR TITLE
        TEXT CONTENT
        VARCHAR STATUS_CD "코드 CMPL_STATUS"
        TEXT ANSWER
        DATETIME END_DT
        DATETIME REG_DT
        CHAR DEL_YN
    }
    TB_COMPLAINT_HIST {
        BIGINT HIST_ID PK
        BIGINT CMPL_ID FK
        VARCHAR BEFORE_STATUS
        VARCHAR AFTER_STATUS
        VARCHAR PROC_ID
        DATETIME PROC_DT
        VARCHAR MEMO
    }
    TB_FILE {
        BIGINT FILE_ID PK
        VARCHAR REF_TYPE
        BIGINT REF_ID
        VARCHAR ORG_FILE_NM
        VARCHAR SAVE_FILE_NM "UUID"
        VARCHAR FILE_PATH
        BIGINT FILE_SIZE
        CHAR DEL_YN
    }
    TB_LOGIN_LOG {
        BIGINT LOG_ID PK
        VARCHAR USER_ID
        VARCHAR LOGIN_IP
        DATETIME LOGIN_DT
        CHAR SUCCESS_YN
        VARCHAR FAIL_REASON
    }
```

## 설계 포인트

| 항목 | 내용 | 이유 |
|---|---|---|
| 네이밍 | `TB_` 접두어, 대문자 스네이크, `_YN` `_CD` `_DT` `_NM` 접미어 | 공공 표준 용어 체계와 비슷하게 |
| 공통 컬럼 | `REG_ID / REG_DT / MOD_ID / MOD_DT` | 누가·언제 만들고 고쳤는지 추적 |
| 논리 삭제 | `DEL_YN = 'Y'` | 실수 복구, 감사 대응, 다른 테이블이 참조 중인 행 보호 |
| 공통코드 | 민원유형·처리상태는 `TB_CODE` 로 관리 | 유형이 늘어도 코드 관리 화면에서 추가만 하면 됨 |
| 첨부 테이블 1개 | `REF_TYPE + REF_ID` 로 공지/민원 구분 | 업로드·다운로드 로직을 하나로 재사용 |
| 처리 이력 분리 | 상태 변경마다 `TB_COMPLAINT_HIST` INSERT | 현재 상태(민원)와 변경 과정(이력)을 분리 |
| TB_FILE / TB_LOGIN_LOG FK 없음 | 다형 참조(REF_TYPE), 없는 아이디 로그인 시도도 기록해야 함 | FK 를 걸 수 없는 구조이므로 인덱스만 |
| 성능 인덱스 | 기본 스키마에는 일부러 넣지 않음 | 유지보수 Issue #3 에서 측정 후 추가 (`db/02_index_tuning.sql`) |
