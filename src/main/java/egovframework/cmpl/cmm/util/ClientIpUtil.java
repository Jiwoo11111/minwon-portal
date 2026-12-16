package egovframework.cmpl.cmm.util;

import javax.servlet.http.HttpServletRequest;

/** 접속 IP 조회 (로드밸런서/프록시 뒤에 있을 때 X-Forwarded-For 우선) */
public final class ClientIpUtil {

    private ClientIpUtil() {}

    public static String getClientIp(HttpServletRequest request) {
        String ip = request.getHeader("X-Forwarded-For");
        if (ip != null && !ip.isEmpty() && !"unknown".equalsIgnoreCase(ip)) {
            // "client, proxy1, proxy2" 형태면 첫 번째가 실제 클라이언트
            ip = ip.split(",")[0].trim();
        } else {
            ip = request.getRemoteAddr();
        }
        // 컬럼 길이(45) 초과 방지
        return ip.length() > 45 ? ip.substring(0, 45) : ip;
    }
}
