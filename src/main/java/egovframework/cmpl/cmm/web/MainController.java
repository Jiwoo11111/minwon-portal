package egovframework.cmpl.cmm.web;

import javax.annotation.Resource;
import javax.servlet.http.HttpServletRequest;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

import egovframework.cmpl.cmm.util.SessionUtil;
import egovframework.cmpl.cmm.vo.LoginVO;
import egovframework.cmpl.code.service.CodeService;
import egovframework.cmpl.complaint.service.ComplaintService;
import egovframework.cmpl.notice.service.NoticeService;

@Controller
public class MainController {

    @Resource(name = "noticeService")
    private NoticeService noticeService;

    @Resource(name = "complaintService")
    private ComplaintService complaintService;

    @Resource(name = "codeService")
    private CodeService codeService;

    @GetMapping("/main.do")
    public String main(HttpServletRequest request, Model model) {
        model.addAttribute("noticeList", noticeService.selectRecentNoticeList(5));
        LoginVO loginVO = SessionUtil.getLoginVO(request);
        if (loginVO != null && !loginVO.isAdmin()) {
            model.addAttribute("statusList", codeService.selectUseCodeList(CodeService.GROUP_CMPL_STATUS));
            model.addAttribute("myStatusCount", complaintService.selectMyStatusCount(loginVO.getUserId()));
        }
        return "cmm/main";
    }
}
