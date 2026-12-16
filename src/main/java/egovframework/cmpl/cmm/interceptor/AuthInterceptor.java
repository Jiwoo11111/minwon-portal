package egovframework.cmpl.cmm.interceptor;

import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

import org.springframework.web.servlet.HandlerInterceptor;

import egovframework.cmpl.cmm.util.SessionUtil;

/**
 * 로그인 여부 확인.
 * 비로그인 허용 URL 은 dispatcher-servlet.xml 의 exclude-mapping 으로 관리한다.
 */
public class AuthInterceptor implements HandlerInterceptor {

    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler) throws Exception {
        if (SessionUtil.getLoginVO(request) != null) {
            return true;
        }

        if ("XMLHttpRequest".equals(request.getHeader("X-Requested-With"))) {
            response.sendError(HttpServletResponse.SC_UNAUTHORIZED);
            return false;
        }

        // GET 요청이면 로그인 후 원래 보던 화면으로 돌려보낸다
        String returnUrl = "";
        if ("GET".equalsIgnoreCase(request.getMethod())) {
            String path = request.getRequestURI().substring(request.getContextPath().length());
            String query = request.getQueryString();
            returnUrl = path + (query != null ? "?" + query : "");
        }
        response.sendRedirect(request.getContextPath() + "/login.do"
                + (returnUrl.isEmpty() ? "" : "?returnUrl=" + URLEncoder.encode(returnUrl, StandardCharsets.UTF_8.name())));
        return false;
    }
}
