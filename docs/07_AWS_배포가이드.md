# AWS 배포 가이드 (EC2 + RDS)

```
 사용자 ──HTTP(80)──▶ EC2 (Amazon Linux 2023 · Corretto 11 · Tomcat 9 · minwon.war)
                         │  3306 (보안그룹: EC2 → RDS 만 허용)
                         ▼
                    RDS MariaDB (퍼블릭 액세스 '아니요')
                         
   첨부파일: EC2 의 /data/minwon/upload (선택: S3 로 확장)
```

> ⚠️ **과금 주의** — 프리티어 범위(t2/t3.micro EC2 750시간, db.t3.micro RDS 750시간, 20GB)라도 **인스턴스 2개 이상, 퍼블릭 IPv4, 스냅샷**은 요금이 나올 수 있습니다. 시작하기 전에 1번(예산 알림)부터 하세요. 포트폴리오 제출 기간이 아니면 EC2·RDS 를 **중지**해 두세요 (RDS 는 7일 후 자동 재시작되니 주의).

## 1. 결제 알림 (가장 먼저)
1. AWS 콘솔 → **Billing and Cost Management → Budgets → 예산 생성**
2. 템플릿 **"월별 비용 예산"**, 금액 `5 USD`, 알림 이메일 입력

## 2. 네트워크/보안그룹
| 보안그룹 | 인바운드 | 소스 |
|---|---|---|
| `minwon-ec2-sg` | 22 (SSH) | **내 IP** 만 |
| | 80 (HTTP) | 0.0.0.0/0 |
| `minwon-rds-sg` | 3306 | **`minwon-ec2-sg`** (IP 가 아니라 보안그룹 지정) |

> 면접 포인트: *"RDS 를 퍼블릭으로 열지 않고, EC2 보안그룹에서 오는 3306 만 허용했다. DB 가 인터넷에 노출되면 무차별 대입·취약점 공격 대상이 되기 때문이다."*

## 3. RDS (MariaDB)
1. RDS → 데이터베이스 생성 → **표준 생성 / MariaDB / 프리 티어** 템플릿
2. DB 인스턴스 식별자 `minwon-db`, 마스터 사용자 `admin`, 비밀번호 직접 입력
3. 인스턴스 `db.t3.micro`, 스토리지 20GB, **스토리지 자동 조정 끄기**
4. 연결: **퍼블릭 액세스 아니요**, 보안그룹 `minwon-rds-sg`
5. 추가 구성 → 초기 DB 이름 `minwon`, **자동 백업 보존 1일**(비용 최소화)
6. 파라미터 그룹을 새로 만들어 `time_zone = Asia/Seoul`, `character_set_server = utf8mb4`, `collation_server = utf8mb4_general_ci` 지정 후 적용

## 4. EC2
1. EC2 → 인스턴스 시작 → **Amazon Linux 2023**, `t2.micro`(또는 `t3.micro`), 키 페어 생성(.pem 보관)
2. 보안그룹 `minwon-ec2-sg`
3. 접속 후 설치:
```bash
ssh -i minwon-key.pem ec2-user@<EC2 퍼블릭 IP>

sudo dnf install -y java-11-amazon-corretto-headless mariadb105
# Tomcat 9 (https://tomcat.apache.org/download-90.cgi 에서 최신 9.0.x 버전 번호 확인)
TV=9.0.98
curl -LO https://archive.apache.org/dist/tomcat/tomcat-9/v$TV/bin/apache-tomcat-$TV.tar.gz
sudo mkdir -p /opt/tomcat && sudo tar xzf apache-tomcat-$TV.tar.gz -C /opt/tomcat --strip-components=1
sudo useradd -r -s /sbin/nologin tomcat; sudo chown -R tomcat: /opt/tomcat
sudo mkdir -p /data/minwon/upload && sudo chown -R tomcat: /data/minwon
sudo rm -rf /opt/tomcat/webapps/*          # 기본 예제 앱 제거 (manager 등 노출 방지)

# systemd 서비스 등록 (deploy-ec2.sh 가 systemctl 로 재시작)
sudo tee /etc/systemd/system/tomcat.service >/dev/null <<'UNIT'
[Unit]
Description=Apache Tomcat 9 (minwon)
After=network.target

[Service]
Type=forking
User=tomcat
Group=tomcat
Environment=CATALINA_HOME=/opt/tomcat
Environment=CATALINA_BASE=/opt/tomcat
Environment=CATALINA_PID=/opt/tomcat/temp/tomcat.pid
ExecStart=/opt/tomcat/bin/startup.sh
ExecStop=/opt/tomcat/bin/shutdown.sh
Restart=on-failure

[Install]
WantedBy=multi-user.target
UNIT
sudo systemctl daemon-reload && sudo systemctl enable tomcat
```

## 5. DB 초기화 (EC2 에서 RDS 로 접속)
```bash
RDS=<RDS 엔드포인트>
mysql -h $RDS -u admin -p < db/00_create_db.sql        # minwon 계정 비밀번호를 먼저 수정
mysql -h $RDS -u admin -p minwon < src/main/resources/db/mariadb/schema.sql
mysql -h $RDS -u admin -p minwon < src/main/resources/db/data.sql
```

## 6. 운영 설정 (비밀번호는 저장소에 넣지 않는다)
`/opt/tomcat/bin/setenv.sh` (권한 750, 소유자 tomcat) — 저장소의 `scripts/setenv.sh.example` 참고
```bash
export JAVA_OPTS="$JAVA_OPTS -Dspring.profiles.active=mariadb \
  -DGlobals.DB.Url=jdbc:mariadb://<RDS 엔드포인트>:3306/minwon?characterEncoding=UTF-8 \
  -DGlobals.DB.UserName=minwon -DGlobals.DB.Password=<비밀번호> \
  -DGlobals.fileStorePath=/data/minwon/upload -Duser.timezone=Asia/Seoul -Xms256m -Xmx512m"
```
80 포트로 받기: `/opt/tomcat/conf/server.xml` 의 8080 을 그대로 두고 아래처럼 포워딩
```bash
sudo dnf install -y iptables-services
sudo iptables -t nat -A PREROUTING -p tcp --dport 80 -j REDIRECT --to-port 8080
sudo service iptables save
```

## 7. 배포
로컬에서:
```bash
mvn clean package            # 테스트 통과해야 WAR 생성
./scripts/deploy-ec2.sh <EC2 IP> ~/.ssh/minwon-key.pem
```
`deploy-ec2.sh` 는 WAR 업로드 → 기존 `ROOT` 백업 → 교체 → Tomcat 재시작 → `/main.do` 응답 확인까지 합니다. 실패하면 백업본으로 되돌리는 방법을 출력합니다.

## 8. (선택) GitHub Actions 자동 배포
- `.github/workflows/ci.yml` : push/PR 마다 `mvn verify` (빌드 + JUnit 41건)
- 자동 배포까지 하려면 저장소 **Settings → Secrets** 에 `EC2_HOST`, `EC2_SSH_KEY` 를 등록하고 `ci.yml` 하단 주석의 deploy job 을 활성화

## 9. 점검 체크리스트
- [ ] 브라우저에서 `http://<EC2 IP>/main.do` 접속
- [ ] 시드 관리자 계정으로 로그인 → **비밀번호 즉시 변경** (공개 저장소에 시드 비밀번호가 있음)
- [ ] 민원 신청 + 첨부 업로드 → `/data/minwon/upload/yyyy/MM` 에 UUID 파일 생성 확인
- [ ] 로컬 PC 에서 `mysql -h <RDS>` 접속 시도 → **타임아웃** 나야 정상 (퍼블릭 차단)
- [ ] `/opt/tomcat/logs/minwon.log` 로그 확인
- [ ] README 에 아키텍처 그림과 접속 주소 추가
- [ ] 다 끝나면 EC2/RDS **중지**
