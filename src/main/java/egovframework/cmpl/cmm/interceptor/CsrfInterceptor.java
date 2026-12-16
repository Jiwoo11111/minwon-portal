package egovframework.cmpl.cmm.interceptor;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.util.UUID;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.web.servlet.HandlerInterceptor;

/**
 * CSRF(사이트 간 요청 위조) 방지.
 *  - 세션마다 임의 토큰을 하나 만들어 두고, 화면의 모든 POST 폼에 hidden(_csrf)으로 넣는다.
 *  - 등록/수정/삭제(POST) 요청이 들어오면 토큰이 세션 값과 같은지 확인한다.
 *  - 다른 사이트가 사용자 브라우저로 몰래 요청을 보내도, 그 사이트는 토큰 값을 알 수 없어서 차단된다.
 */
public class CsrfInterceptor implements HandlerInterceptor {

    private static final Logger LOGGER = LoggerFactory.getLogger(CsrfInterceptor.class);

    public static final String SESSION_KEY = "CSRF_TOKEN";
    public static final String PARAM_NAME = "_csrf";
    public static final String HEADER_NAME = "X-CSRF-TOKEN";

    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler) throws Exception {
        HttpSession session = request.getSession();
        String sessionToken = (String) session.getAttribute(SESSION_KEY);
        if (sessionToken == null) {
            sessionToken = UUID.randomUUID().toString();
            session.setAttribute(SESSION_KEY, sessionToken);
        }

        if (!"POST".equalsIgnoreCase(request.getMethod())) {
            return true;
        }

        String requestToken = request.getHeader(HEADER_NAME);
        if (requestToken == null) {
            requestToken = request.getParameter(PARAM_NAME);
        }
        if (requestToken == null || !MessageDigest.isEqual(
                sessionToken.getBytes(StandardCharsets.UTF_8), requestToken.getBytes(StandardCharsets.UTF_8))) {
            LOGGER.warn("CSRF 토큰 불일치 uri={} ip={}", request.getRequestURI(), request.getRemoteAddr());
            response.sendError(HttpServletResponse.SC_FORBIDDEN, "잘못된 요청입니다. 페이지를 새로고침한 후 다시 시도해 주세요.");
            return false;
        }
        return true;
    }
}
