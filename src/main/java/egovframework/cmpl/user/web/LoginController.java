package egovframework.cmpl.user.web;

import javax.annotation.Resource;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpSession;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;

import egovframework.cmpl.cmm.exception.BizException;
import egovframework.cmpl.cmm.interceptor.CsrfInterceptor;
import egovframework.cmpl.cmm.util.ClientIpUtil;
import egovframework.cmpl.cmm.vo.LoginVO;
import egovframework.cmpl.user.service.UserService;

@Controller
public class LoginController {

    @Resource(name = "userService")
    private UserService userService;

    @GetMapping("/login.do")
    public String loginForm(@RequestParam(value = "returnUrl", required = false) String returnUrl, Model model) {
        model.addAttribute("returnUrl", returnUrl);
        return "user/login";
    }

    @PostMapping("/loginAction.do")
    public String login(@RequestParam("userId") String userId,
                        @RequestParam("userPw") String userPw,
                        @RequestParam(value = "returnUrl", required = false) String returnUrl,
                        HttpServletRequest request, Model model) {
        LoginVO loginVO;
        try {
            loginVO = userService.login(userId, userPw, ClientIpUtil.getClientIp(request));
        } catch (BizException e) {
            model.addAttribute("message", e.getMessage());
            model.addAttribute("userId", userId);
            model.addAttribute("returnUrl", returnUrl);
            return "user/login";
        }

        // 세션 고정(Session Fixation) 공격 방지 : 로그인 성공 시 세션을 새로 발급
        HttpSession old = request.getSession(false);
        if (old != null) {
            old.invalidate();
        }
        HttpSession session = request.getSession(true);
        session.setAttribute(LoginVO.SESSION_KEY, loginVO);
        session.removeAttribute(CsrfInterceptor.SESSION_KEY);

        if (isSafeReturnUrl(returnUrl)) {
            return "redirect:" + returnUrl;
        }
        return loginVO.isAdmin() ? "redirect:/admin/complaint/list.do" : "redirect:/main.do";
    }

    @PostMapping("/logout.do")
    public String logout(HttpServletRequest request) {
        HttpSession session = request.getSession(false);
        if (session != null) {
            session.invalidate();
        }
        return "redirect:/main.do";
    }

    /** 오픈 리다이렉트 방지 : 우리 사이트 내부 경로만 허용 (//evil.com, http://... 차단) */
    static boolean isSafeReturnUrl(String url) {
        return url != null && url.startsWith("/") && !url.startsWith("//") && !url.contains("\\")
                && !url.contains("\r") && !url.contains("\n");
    }
}
