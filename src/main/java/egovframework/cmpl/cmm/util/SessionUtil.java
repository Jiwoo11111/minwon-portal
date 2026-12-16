package egovframework.cmpl.cmm.util;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpSession;

import egovframework.cmpl.cmm.vo.LoginVO;

public final class SessionUtil {

    private SessionUtil() {}

    /** 로그인 사용자 (없으면 null) */
    public static LoginVO getLoginVO(HttpServletRequest request) {
        HttpSession session = request.getSession(false);
        if (session == null) {
            return null;
        }
        Object o = session.getAttribute(LoginVO.SESSION_KEY);
        return (o instanceof LoginVO) ? (LoginVO) o : null;
    }
}
