#!/usr/bin/env bash
# =====================================================================
# EC2 수동 배포 스크립트
#   사용법 : ./scripts/deploy-ec2.sh <EC2_HOST> <PEM_PATH>
#   전제   : EC2 에 /opt/tomcat 설치, systemd 서비스 이름 tomcat (docs/07 참고)
# =====================================================================
set -euo pipefail
HOST=${1:?EC2 호스트(IP)를 입력하세요}
KEY=${2:?pem 키 경로를 입력하세요}
WAR=target/minwon.war
TS=$(date +%Y%m%d%H%M%S)

[ -f "$WAR" ] || { echo "WAR 가 없습니다. 먼저 mvn clean package 실행"; exit 1; }

echo "1) WAR 업로드"
scp -i "$KEY" "$WAR" "ec2-user@$HOST:/tmp/minwon.war"

echo "2) 백업 후 교체, 재시작"
ssh -i "$KEY" "ec2-user@$HOST" bash -s <<REMOTE
set -e
sudo mkdir -p /opt/tomcat/backup
if [ -f /opt/tomcat/webapps/ROOT.war ]; then sudo cp /opt/tomcat/webapps/ROOT.war /opt/tomcat/backup/ROOT_$TS.war; fi
sudo systemctl stop tomcat || true
sudo rm -rf /opt/tomcat/webapps/ROOT /opt/tomcat/webapps/ROOT.war
sudo mv /tmp/minwon.war /opt/tomcat/webapps/ROOT.war
sudo chown tomcat: /opt/tomcat/webapps/ROOT.war
sudo systemctl start tomcat
REMOTE

echo "3) 기동 확인"
for i in $(seq 1 30); do
  code=$(curl -s -o /dev/null -w '%{http_code}' "http://$HOST/main.do" || true)
  if [ "$code" = "200" ]; then echo "배포 성공 : http://$HOST/main.do"; exit 0; fi
  sleep 3
done
echo "응답 확인 실패. 로그 확인: ssh ... 'sudo tail -200 /opt/tomcat/logs/minwon.log'"
echo "되돌리기: 백업본 /opt/tomcat/backup/ROOT_$TS.war 를 webapps/ROOT.war 로 복사 후 재시작"
exit 1
