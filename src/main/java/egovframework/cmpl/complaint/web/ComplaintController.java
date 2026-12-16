package egovframework.cmpl.complaint.web;

import java.util.List;

import javax.annotation.Resource;

import org.egovframe.rte.ptl.mvc.tags.ui.pagination.PaginationInfo;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.SessionAttribute;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import egovframework.cmpl.cmm.util.PageUtil;
import egovframework.cmpl.cmm.vo.LoginVO;
import egovframework.cmpl.code.service.CodeService;
import egovframework.cmpl.complaint.service.ComplaintSearchVO;
import egovframework.cmpl.complaint.service.ComplaintService;
import egovframework.cmpl.complaint.service.ComplaintVO;
import egovframework.cmpl.file.service.FileService;
import egovframework.cmpl.file.service.FileVO;

/** 사용자 : 민원 신청 / 내 민원 조회 */
@Controller
@RequestMapping("/complaint")
public class ComplaintController {

    @Resource(name = "complaintService")
    private ComplaintService complaintService;

    @Resource(name = "codeService")
    private CodeService codeService;

    @Resource(name = "fileService")
    private FileService fileService;

    @GetMapping("/form.do")
    public String form(Model model) {
        model.addAttribute("typeList", codeService.selectUseCodeList(CodeService.GROUP_CMPL_TYPE));
        return "complaint/form";
    }

    @PostMapping("/insert.do")
    public String insert(@SessionAttribute(LoginVO.SESSION_KEY) LoginVO loginVO,
                         @RequestParam("cmplTypeCd") String cmplTypeCd,
                         @RequestParam("title") String title,
                         @RequestParam("content") String content,
                         @RequestParam(value = "files", required = false) List<MultipartFile> files,
                         RedirectAttributes redirect) {
        ComplaintVO vo = new ComplaintVO();
        vo.setUserId(loginVO.getUserId());
        vo.setCmplTypeCd(cmplTypeCd);
        vo.setTitle(title);
        vo.setContent(content);
        long id = complaintService.insertComplaint(vo, files);
        redirect.addFlashAttribute("msg", "민원이 신청되었습니다. (민원번호 " + id + ")");
        return "redirect:/complaint/view.do?cmplId=" + id;
    }

    @GetMapping("/myList.do")
    public String myList(@SessionAttribute(LoginVO.SESSION_KEY) LoginVO loginVO,
                         @ModelAttribute("searchVO") ComplaintSearchVO searchVO, Model model) {
        // 요청 파라미터에 userId 를 넣어 보내도 무시하고 항상 세션 사용자로 조회
        searchVO.setUserId(loginVO.getUserId());
        PaginationInfo paginationInfo = PageUtil.paging(searchVO);
        paginationInfo.setTotalRecordCount(complaintService.selectMyComplaintListCnt(searchVO));
        model.addAttribute("resultList", complaintService.selectMyComplaintList(searchVO));
        model.addAttribute("paginationInfo", paginationInfo);
        model.addAttribute("statusList", codeService.selectUseCodeList(CodeService.GROUP_CMPL_STATUS));
        return "complaint/myList";
    }

    @GetMapping("/view.do")
    public String view(@SessionAttribute(LoginVO.SESSION_KEY) LoginVO loginVO,
                       @RequestParam("cmplId") long cmplId, Model model) {
        model.addAttribute("complaint", complaintService.selectComplaintForUser(cmplId, loginVO));
        model.addAttribute("fileList", fileService.selectFileList(FileVO.REF_COMPLAINT, cmplId));
        model.addAttribute("histList", complaintService.selectHistList(cmplId));
        return "complaint/myView";
    }

    @PostMapping("/cancel.do")
    public String cancel(@SessionAttribute(LoginVO.SESSION_KEY) LoginVO loginVO,
                         @RequestParam("cmplId") long cmplId, RedirectAttributes redirect) {
        complaintService.cancelComplaint(cmplId, loginVO.getUserId());
        redirect.addFlashAttribute("msg", "민원 신청이 취소되었습니다.");
        return "redirect:/complaint/myList.do";
    }
}
