package egovframework.cmpl.user.web;

import javax.annotation.Resource;

import org.egovframe.rte.ptl.mvc.tags.ui.pagination.PaginationInfo;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import egovframework.cmpl.cmm.util.PageUtil;
import egovframework.cmpl.user.service.UserSearchVO;
import egovframework.cmpl.user.service.UserService;

@Controller
@RequestMapping("/admin/user")
public class UserAdminController {

    @Resource(name = "userService")
    private UserService userService;

    @GetMapping("/list.do")
    public String list(@ModelAttribute("searchVO") UserSearchVO searchVO, Model model) {
        PaginationInfo paginationInfo = PageUtil.paging(searchVO);
        paginationInfo.setTotalRecordCount(userService.selectUserListCnt(searchVO));
        model.addAttribute("resultList", userService.selectUserList(searchVO));
        model.addAttribute("paginationInfo", paginationInfo);
        return "admin/user/list";
    }

    @PostMapping("/unlock.do")
    public String unlock(@RequestParam("userId") String userId, RedirectAttributes redirect) {
        userService.unlockUser(userId);
        redirect.addFlashAttribute("msg", userId + " 계정의 잠금을 해제했습니다.");
        return "redirect:/admin/user/list.do";
    }

    @GetMapping("/loginLog.do")
    public String loginLog(@ModelAttribute("searchVO") UserSearchVO searchVO, Model model) {
        PaginationInfo paginationInfo = PageUtil.paging(searchVO);
        paginationInfo.setTotalRecordCount(userService.selectLoginLogListCnt(searchVO));
        model.addAttribute("resultList", userService.selectLoginLogList(searchVO));
        model.addAttribute("paginationInfo", paginationInfo);
        return "admin/user/loginLog";
    }
}
