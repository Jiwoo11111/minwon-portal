-- =====================================================================
-- [유지보수 Issue #3] 민원 목록 조회 성능 개선 : 인덱스 추가 전후 비교
--   1) 아래 "측정 쿼리"를 인덱스 추가 전에 EXPLAIN / 실행시간 기록
--   2) 인덱스 생성
--   3) 같은 쿼리를 다시 EXPLAIN / 실행시간 기록 → 결과를 Issue 에 표로 남긴다
-- =====================================================================

-- ---------- 측정 쿼리 (관리자 민원 목록 : 상태 필터 + 기간 + 최신순 10건) ----------
EXPLAIN
SELECT C.CMPL_ID, C.TITLE, C.STATUS_CD, C.REG_DT
  FROM TB_COMPLAINT C
 WHERE C.DEL_YN = 'N'
   AND C.STATUS_CD = 'S01'
   AND C.REG_DT >= '2026-01-01'
 ORDER BY C.CMPL_ID DESC
 LIMIT 10 OFFSET 0;

-- 건수 쿼리 (페이징용 COUNT 가 실제로 더 느린 경우가 많다)
EXPLAIN
SELECT COUNT(*) FROM TB_COMPLAINT C
 WHERE C.DEL_YN = 'N' AND C.STATUS_CD = 'S01' AND C.REG_DT >= '2026-01-01';

-- 실행시간 측정 (MariaDB) : 세션 프로파일링
SET profiling = 1;
SELECT COUNT(*) FROM TB_COMPLAINT C WHERE C.DEL_YN = 'N' AND C.STATUS_CD = 'S01' AND C.REG_DT >= '2026-01-01';
SHOW PROFILES;

-- ---------- 인덱스 생성 ----------
-- 상태(=) 조건을 앞에, 범위(>=) 조건인 등록일을 뒤에 둔다 (복합 인덱스는 '같음 → 범위' 순서)
CREATE INDEX IDX_COMPLAINT_STATUS_REG ON TB_COMPLAINT (STATUS_CD, REG_DT);

-- 통계 화면의 YEAR(REG_DT) 조건은 컬럼을 함수로 감싸서 인덱스를 못 탄다.
--  → 개선안 : WHERE REG_DT >= '2026-01-01' AND REG_DT < '2027-01-01' 형태로 SQL 수정 (Issue 에 함께 기록)
CREATE INDEX IDX_COMPLAINT_REG ON TB_COMPLAINT (REG_DT);

ANALYZE TABLE TB_COMPLAINT;

-- ---------- 인덱스 생성 후 같은 쿼리 다시 측정 ----------
EXPLAIN
SELECT C.CMPL_ID, C.TITLE, C.STATUS_CD, C.REG_DT
  FROM TB_COMPLAINT C
 WHERE C.DEL_YN = 'N' AND C.STATUS_CD = 'S01' AND C.REG_DT >= '2026-01-01'
 ORDER BY C.CMPL_ID DESC
 LIMIT 10 OFFSET 0;

SELECT COUNT(*) FROM TB_COMPLAINT C WHERE C.DEL_YN = 'N' AND C.STATUS_CD = 'S01' AND C.REG_DT >= '2026-01-01';
SHOW PROFILES;

-- 되돌리기(롤백 계획) : DROP INDEX IDX_COMPLAINT_STATUS_REG ON TB_COMPLAINT;  DROP INDEX IDX_COMPLAINT_REG ON TB_COMPLAINT;
