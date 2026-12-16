package egovframework.cmpl.user.web;

import java.util.HashMap;
import java.util.Map;

import javax.annotation.Resource;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseBody;
import org.springframework.web.bind.annotation.SessionAttribute;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import egovframework.cmpl.cmm.exception.BizException;
import egovframework.cmpl.cmm.vo.LoginVO;
import egovframework.cmpl.user.service.UserService;
import egovframework.cmpl.user.service.UserVO;

@Controller
public class UserController {

    @Resource(name = "userService")
    private UserService userService;

    @GetMapping("/join.do")
    public String joinForm(Model model) {
        model.addAttribute("userVO", new UserVO());
        return "user/join";
    }

    @PostMapping("/joinAction.do")
    public String join(@ModelAttribute("userVO") UserVO userVO, Model model, RedirectAttributes redirect) {
        try {
            userService.join(userVO);
        } catch (BizException e) {
            // 입력값은 유지하되 비밀번호는 다시 입력받는다
            userVO.setUserPw(null);
            userVO.setUserPwConfirm(null);
            model.addAttribute("message", e.getMessage());
            return "user/join";
        }
        redirect.addFlashAttribute("msg", "회원가입이 완료되었습니다. 로그인해 주세요.");
        return "redirect:/login.do";
    }

    /** 아이디 중복 확인 (AJAX) */
    @GetMapping("/idCheck.do")
    @ResponseBody
    public Map<String, Object> idCheck(@RequestParam("userId") String userId) {
        Map<String, Object> result = new HashMap<>();
        boolean usable = userService.isUsableUserId(userId);
        result.put("usable", usable);
        result.put("message", usable ? "사용할 수 있는 아이디입니다." : "사용할 수 없는 아이디입니다. (형식 오류 또는 중복)");
        return result;
    }

    @GetMapping("/mypage.do")
    public String mypage(@SessionAttribute(LoginVO.SESSION_KEY) LoginVO loginVO, Model model) {
        model.addAttribute("user", userService.selectUser(loginVO.getUserId()));
        return "user/mypage";
    }

    @PostMapping("/mypage/update.do")
    public String updateMyInfo(@SessionAttribute(LoginVO.SESSION_KEY) LoginVO loginVO,
                               @RequestParam(value = "telNo", required = false) String telNo,
                               @RequestParam(value = "email", required = false) String email,
                               RedirectAttributes redirect) {
        UserVO vo = new UserVO();
        vo.setUserId(loginVO.getUserId());   // 수정 대상은 항상 세션의 본인
        vo.setTelNo(telNo);
        vo.setEmail(email);
        userService.updateMyInfo(vo);
        redirect.addFlashAttribute("msg", "회원정보가 수정되었습니다.");
        return "redirect:/mypage.do";
    }

    @PostMapping("/mypage/password.do")
    public String changePassword(@SessionAttribute(LoginVO.SESSION_KEY) LoginVO loginVO,
                                 @RequestParam("currentPw") String currentPw,
                                 @RequestParam("newPw") String newPw,
                                 @RequestParam("newPwConfirm") String newPwConfirm,
                                 RedirectAttributes redirect) {
        userService.changePassword(loginVO.getUserId(), currentPw, newPw, newPwConfirm);
        redirect.addFlashAttribute("msg", "비밀번호가 변경되었습니다.");
        return "redirect:/mypage.do";
    }
}
