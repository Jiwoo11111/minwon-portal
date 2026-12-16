-- =====================================================================
-- DB / 계정 생성 (MariaDB root 또는 RDS 마스터 계정으로 1회 실행)
-- 비밀번호는 반드시 바꿔서 사용하세요. (이 파일에 실제 비밀번호를 커밋하지 말 것)
-- =====================================================================
CREATE DATABASE IF NOT EXISTS minwon DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci;

-- 애플리케이션 전용 계정 : minwon DB 에 대한 DML 권한만 (DROP/GRANT 등 불가 → 최소 권한 원칙)
CREATE USER IF NOT EXISTS 'minwon'@'%' IDENTIFIED BY 'CHANGE_ME_STRONG_PASSWORD';
GRANT SELECT, INSERT, UPDATE, DELETE ON minwon.* TO 'minwon'@'%';
FLUSH PRIVILEGES;

-- 이후 순서
--   mysql -h <host> -u <관리자계정> -p minwon < src/main/resources/db/mariadb/schema.sql
--   mysql -h <host> -u <관리자계정> -p minwon < src/main/resources/db/data.sql
