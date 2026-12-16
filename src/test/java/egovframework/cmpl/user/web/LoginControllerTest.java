package egovframework.cmpl.user.web;

import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import org.junit.Test;

/** 로그인 후 이동 주소(returnUrl) 검증 : 오픈 리다이렉트 방지 */
public class LoginControllerTest {

    @Test
    public void 내부_경로만_허용() {
        assertTrue(LoginController.isSafeReturnUrl("/complaint/myList.do"));
        assertTrue(LoginController.isSafeReturnUrl("/complaint/view.do?cmplId=3"));
    }

    @Test
    public void 외부_주소는_거부() {
        assertFalse(LoginController.isSafeReturnUrl("https://evil.com"));
        assertFalse(LoginController.isSafeReturnUrl("//evil.com"));
        assertFalse(LoginController.isSafeReturnUrl("/\\evil.com"));
        assertFalse(LoginController.isSafeReturnUrl("/main.do\r\nSet-Cookie: x=y"));
        assertFalse(LoginController.isSafeReturnUrl(null));
        assertFalse(LoginController.isSafeReturnUrl(""));
    }
}
