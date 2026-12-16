#!/usr/bin/env bash
# =====================================================================
# 통합(시나리오) 테스트 : 실행 중인 서버에 실제 HTTP 요청을 보내 결과를 확인한다.
#   사용법 : ./scripts/smoke-test.sh [BASE_URL]
#   기본값 : http://localhost:8080/minwon
#   ※ 로컬(H2) 프로파일 전제. 서버를 재시작하면 데이터가 초기화되므로 여러 번 돌려도 된다.
#   ※ 시연용 계정은 src/main/resources/db/data.sql 상단 주석 참고
# =====================================================================
BASE=${1:-http://localhost:8080/minwon}
WORK=$(mktemp -d)
PASS=0; FAIL=0
ADMIN_PW='admin1234!'; USER_PW='user1234!'

ok()   { echo "  [PASS] $1"; PASS=$((PASS+1)); }
ng()   { echo "  [FAIL] $1"; FAIL=$((FAIL+1)); }
check(){ if [ "$2" = "$3" ]; then ok "$1 (기대 $3 / 실제 $2)"; else ng "$1 (기대 $3 / 실제 $2)"; fi; }
token(){ curl -s -b "$1" -c "$1" "$BASE/$2" | grep -o 'name="_csrf" value="[^"]*"' | head -1 | sed 's/.*value="//;s/"//'; }
login(){ # $1=jar $2=id $3=pw → 최종 응답코드
    local t; t=$(token "$1" login.do)
    curl -s -o /dev/null -w "%{http_code}" -b "$1" -c "$1" --data-urlencode "_csrf=$t" \
         --data-urlencode "userId=$2" --data-urlencode "userPw=$3" "$BASE/loginAction.do"; }

echo "▶ 대상: $BASE"
A=$WORK/admin.jar; login "$A" admin "$ADMIN_PW" >/dev/null
failcnt(){ curl -s -b "$A" "$BASE/admin/user/loginLog.do?searchKeyword=user5&searchSuccessYn=N" | grep -o '전체 <b>[0-9]*</b>건' | sed 's/[^0-9]//g'; }
BEFORE=$(failcnt)
# 이전 실행에서 잠긴 user5 를 풀어 두어 여러 번 실행해도 같은 결과가 나오게 한다
T=$(token "$A" admin/user/list.do); curl -s -o /dev/null -b "$A" --data-urlencode "_csrf=$T" -d "userId=user5" "$BASE/admin/user/unlock.do"

echo "TC-001 비밀번호 5회 오류 → 계정 잠금"
J=$WORK/lock.jar
for i in 1 2 3 4 5; do login "$J" user5 'wrong-pass!1' >/dev/null; done
BODY=$(t=$(token "$J" login.do); curl -s -b "$J" -c "$J" --data-urlencode "_csrf=$t" --data-urlencode "userId=user5" --data-urlencode "userPw=$USER_PW" "$BASE/loginAction.do")
echo "$BODY" | grep -q "계정이 잠겼습니다" && ok "올바른 비밀번호로도 로그인 거부 + 잠금 안내" || ng "잠금 미동작"

echo "TC-002 일반사용자가 /admin URL 직접 접근 → 차단"
U=$WORK/user1.jar; login "$U" user1 "$USER_PW" >/dev/null
check "/admin/complaint/list.do" "$(curl -s -o /dev/null -w '%{http_code}' -b "$U" "$BASE/admin/complaint/list.do")" 403
check "/admin/user/list.do"      "$(curl -s -o /dev/null -w '%{http_code}' -b "$U" "$BASE/admin/user/list.do")" 403

echo "TC-003 비로그인 상태로 민원신청 화면 → 로그인 화면으로 이동"
LOC=$(curl -s -o /dev/null -w '%{redirect_url}' "$BASE/complaint/form.do")
echo "$LOC" | grep -q "login.do?returnUrl=" && ok "로그인 페이지로 리다이렉트 ($LOC)" || ng "리다이렉트 안 됨: $LOC"

echo "TC-004 남의 민원 번호를 URL 에 넣어 조회 (IDOR) → 차단"
# user2 가 신청한 민원 번호를 관리자 목록에서 하나 찾는다 (관리자 상세 화면에서 아이디 확인)
OTHER=""
for id in $(seq 1 48); do
  if curl -s -b "$A" "$BASE/admin/complaint/view.do?cmplId=$id" | grep -q "(user2)"; then OTHER=$id; break; fi
done
check "user1 → user2 의 민원($OTHER) 조회" "$(curl -s -o /dev/null -w '%{http_code}' -b "$U" "$BASE/complaint/view.do?cmplId=$OTHER")" 403

echo "TC-005 CSRF 토큰 없는 POST → 거부"
check "토큰 없이 민원 취소 요청" "$(curl -s -o /dev/null -w '%{http_code}' -b "$U" -d 'cmplId=1' "$BASE/complaint/cancel.do")" 403

echo "TC-006 .jsp 파일 업로드 → 거부"
echo '<% out.println("hacked"); %>' > "$WORK/shell.jsp"
T=$(token "$U" complaint/form.do)
R=$(curl -s -b "$U" -F "_csrf=$T" -F "cmplTypeCd=T01" -F "title=업로드테스트" -F "content=내용" -F "files=@$WORK/shell.jsp" "$BASE/complaint/insert.do")
echo "$R" | grep -q "첨부할 수 없는 파일 형식" && ok "확장자 화이트리스트로 거부" || ng ".jsp 업로드가 거부되지 않음"

echo "TC-007 정상 민원 신청 (한글 파일명 첨부) → 등록 + 이력 + 다운로드 파일명 유지"
printf '테스트 첨부 파일입니다.\n' > "$WORK/현장사진_설명.txt"
T=$(token "$U" complaint/form.do)
LOC=$(curl -s -o /dev/null -w '%{redirect_url}' -b "$U" -F "_csrf=$T" -F "cmplTypeCd=T01" -F "title=스모크테스트 민원" \
      -F "content=가로등 고장 신고" -F "files=@$WORK/현장사진_설명.txt" "$BASE/complaint/insert.do")
NEWID=$(echo "$LOC" | sed -n 's/.*cmplId=\([0-9]*\).*/\1/p')
[ -n "$NEWID" ] && ok "민원 등록됨 (번호 $NEWID)" || ng "민원 등록 실패"
VIEW=$(curl -s -b "$U" "$BASE/complaint/view.do?cmplId=$NEWID")
echo "$VIEW" | grep -q "민원 신청" && ok "최초 이력(신청) 저장됨" || ng "이력 없음"
FID=$(echo "$VIEW" | grep -o 'download.do?fileId=[0-9]*' | head -1 | cut -d= -f2)
CD=$(curl -s -D - -o /dev/null -b "$U" "$BASE/file/download.do?fileId=$FID" | grep -i '^content-disposition')
echo "$CD" | grep -q "filename\*=UTF-8''%ED%98%84%EC%9E%A5" && ok "한글 파일명 RFC5987 인코딩 헤더" || ng "파일명 헤더 이상: $CD"
check "다른 사용자(user2)가 이 첨부 다운로드" "$(J2=$WORK/u2.jar; login $J2 user2 "$USER_PW" >/dev/null; curl -s -o /dev/null -w '%{http_code}' -b $J2 "$BASE/file/download.do?fileId=$FID")" 403

echo "TC-008 관리자 상태 변경 규칙 (신청→완료 건너뛰기 불가, 반려 사유 필수)"
T=$(token "$A" admin/complaint/list.do)
R=$(curl -s -b "$A" --data-urlencode "_csrf=$T" -d "cmplId=$NEWID&toStatus=S04" --data-urlencode "procText=바로완료" "$BASE/admin/complaint/changeStatus.do")
echo "$R" | grep -q "변경할 수 없습니다" && ok "S01→S04 직접 변경 거부" || ng "단계 건너뛰기가 허용됨"
R=$(curl -s -b "$A" --data-urlencode "_csrf=$T" -d "cmplId=$NEWID&toStatus=S05&procText=" "$BASE/admin/complaint/changeStatus.do")
echo "$R" | grep -q "반려 사유를 입력" && ok "반려 사유 없으면 거부" || ng "사유 없이 반려됨"
for s in S02 S03; do curl -s -o /dev/null -b "$A" --data-urlencode "_csrf=$T" -d "cmplId=$NEWID&toStatus=$s" "$BASE/admin/complaint/changeStatus.do"; done
curl -s -o /dev/null -b "$A" --data-urlencode "_csrf=$T" -d "cmplId=$NEWID&toStatus=S04" --data-urlencode "procText=현장 확인 후 교체 완료했습니다." "$BASE/admin/complaint/changeStatus.do"
HC=$(curl -s -b "$U" "$BASE/complaint/view.do?cmplId=$NEWID" | grep -c '<li>')
VIEW=$(curl -s -b "$U" "$BASE/complaint/view.do?cmplId=$NEWID")
echo "$VIEW" | grep -q "교체 완료했습니다" && ok "완료 답변이 민원인 화면에 표시" || ng "답변 미표시"
check "처리 이력 건수(신청/접수/처리중/완료)" "$(echo "$VIEW" | grep -c 'class="when"')" 4

echo "TC-009 정렬 파라미터 SQL Injection 시도 → 무시하고 정상 처리"
check "sortKey=1;DROP TABLE TB_USER" "$(curl -s -o /dev/null -w '%{http_code}' -b "$A" "$BASE/admin/complaint/list.do?sortKey=1%3BDROP%20TABLE%20TB_USER")" 200
check "검색어 ' OR '1'='1" "$(curl -s -b "$A" "$BASE/admin/complaint/list.do?searchKeyword=%27%20OR%20%271%27%3D%271" | grep -o '전체 <b>[0-9,]*</b>건' | sed 's/[^0-9]//g')" 0

echo "TC-010 공지 내용 XSS → 스크립트가 실행되지 않게 이스케이프"
T=$(token "$A" admin/notice/form.do)
LOC=$(curl -s -o /dev/null -w '%{redirect_url}' -b "$A" -F "_csrf=$T" --form-string "title=<script>alert(1)</script>XSS" --form-string "content=<img src=x onerror=alert(1)>" "$BASE/admin/notice/insert.do")
NID=$(echo "$LOC" | sed -n 's/.*noticeId=\([0-9]*\).*/\1/p')
PAGE=$(curl -s "$BASE/notice/view.do?noticeId=$NID")
echo "$PAGE" | grep -q '&lt;img src=x onerror=alert(1)&gt;' && ! echo "$PAGE" | grep -q '<img src=x' && ok "본문 이스케이프" || ng "본문 XSS"
echo "$PAGE" | grep -q '&lt;script&gt;alert(1)&lt;/script&gt;XSS' && ok "제목 이스케이프" || ng "제목 XSS"

echo "TC-011 존재하지 않는 페이지/잘못된 파라미터 → 공통 에러 페이지 (스택트레이스 노출 없음)"
R=$(curl -s "$BASE/notice/view.do?noticeId=abc")
echo "$R" | grep -q "잘못된 요청" && ! echo "$R" | grep -qi "exception" && ok "400 공통 에러 화면" || ng "에러 화면 이상"
check "없는 공지 번호" "$(curl -s -o /dev/null -w '%{http_code}' "$BASE/notice/view.do?noticeId=99999")" 404

echo "TC-012 관리자 엑셀 다운로드"
curl -s -b "$A" -o "$WORK/list.xlsx" "$BASE/admin/complaint/excel.do"
file "$WORK/list.xlsx" | grep -qiE "Excel|Zip|OOXML" && ok "xlsx 생성 ($(wc -c < "$WORK/list.xlsx" | tr -d ' ') bytes)" || ng "엑셀 아님"

echo "TC-013 로그인 성공/실패가 접속 로그에 기록"
check "이번 실행에서 늘어난 user5 실패 로그(5회 오류 + 잠긴 상태 시도 1회)" "$(( $(failcnt) - BEFORE ))" 6

echo
echo "결과 : PASS $PASS / FAIL $FAIL"
rm -rf "$WORK"
[ $FAIL -eq 0 ]
