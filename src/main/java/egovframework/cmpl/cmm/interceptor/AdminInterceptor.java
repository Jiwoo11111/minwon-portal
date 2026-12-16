package egovframework.cmpl.cmm.interceptor;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.web.servlet.HandlerInterceptor;

import egovframework.cmpl.cmm.util.SessionUtil;
import egovframework.cmpl.cmm.vo.LoginVO;

/**
 * /admin/** 접근 제어. 메뉴를 숨기는 것만으로는 부족하다.
 * URL 을 직접 입력해도 서버에서 권한을 다시 확인해야 한다.
 */
public class AdminInterceptor implements HandlerInterceptor {

    private static final Logger LOGGER = LoggerFactory.getLogger(AdminInterceptor.class);

    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler) throws Exception {
        LoginVO loginVO = SessionUtil.getLoginVO(request);
        if (loginVO != null && loginVO.isAdmin()) {
            return true;
        }
        LOGGER.warn("관리자 URL 무단 접근 시도 uri={} user={}", request.getRequestURI(),
                loginVO == null ? "-" : loginVO.getUserId());
        response.sendError(HttpServletResponse.SC_FORBIDDEN, "관리자만 접근할 수 있습니다.");
        return false;
    }
}
