package egovframework.cmpl.complaint.web;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import javax.annotation.Resource;
import javax.servlet.http.HttpServletResponse;

import org.egovframe.rte.ptl.mvc.tags.ui.pagination.PaginationInfo;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.SessionAttribute;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import egovframework.cmpl.cmm.util.PageUtil;
import egovframework.cmpl.cmm.vo.LoginVO;
import egovframework.cmpl.code.service.CodeService;
import egovframework.cmpl.code.service.CodeVO;
import egovframework.cmpl.complaint.service.ComplaintSearchVO;
import egovframework.cmpl.complaint.service.ComplaintService;
import egovframework.cmpl.complaint.service.ComplaintStatus;
import egovframework.cmpl.complaint.service.ComplaintVO;
import egovframework.cmpl.file.service.FileService;
import egovframework.cmpl.file.service.FileVO;

/** 관리자 : 민원 목록 / 상세 / 상태 변경 / 엑셀 */
@Controller
@RequestMapping("/admin/complaint")
public class ComplaintAdminController {

    @Resource(name = "complaintService")
    private ComplaintService complaintService;

    @Resource(name = "codeService")
    private CodeService codeService;

    @Resource(name = "fileService")
    private FileService fileService;

    @Resource(name = "complaintExcelWriter")
    private ComplaintExcelWriter complaintExcelWriter;

    @GetMapping("/list.do")
    public String list(@ModelAttribute("searchVO") ComplaintSearchVO searchVO, Model model) {
        searchVO.setUserId(null);
        PaginationInfo paginationInfo = PageUtil.paging(searchVO);
        paginationInfo.setTotalRecordCount(complaintService.selectComplaintListCnt(searchVO));
        model.addAttribute("resultList", complaintService.selectComplaintList(searchVO));
        model.addAttribute("paginationInfo", paginationInfo);
        model.addAttribute("statusList", codeService.selectUseCodeList(CodeService.GROUP_CMPL_STATUS));
        model.addAttribute("typeList", codeService.selectUseCodeList(CodeService.GROUP_CMPL_TYPE));
        return "admin/complaint/list";
    }

    @GetMapping("/view.do")
    public String view(@RequestParam("cmplId") long cmplId,
                       @ModelAttribute("searchVO") ComplaintSearchVO searchVO, Model model) {
        ComplaintVO complaint = complaintService.selectComplaint(cmplId);
        model.addAttribute("complaint", complaint);
        model.addAttribute("fileList", fileService.selectFileList(FileVO.REF_COMPLAINT, cmplId));
        model.addAttribute("histList", complaintService.selectHistList(cmplId));

        // 현재 상태에서 바꿀 수 있는 상태만 셀렉트박스에 보여준다
        Map<String, String> statusNames = codeService.selectCodeNameMap(CodeService.GROUP_CMPL_STATUS);
        List<CodeVO> nextList = new ArrayList<>();
        for (String code : ComplaintStatus.nextStatuses(complaint.getStatusCd())) {
            CodeVO c = new CodeVO();
            c.setCode(code);
            c.setCodeNm(statusNames.get(code));
            nextList.add(c);
        }
        model.addAttribute("nextStatusList", nextList);
        return "admin/complaint/view";
    }

    @PostMapping("/changeStatus.do")
    public String changeStatus(@SessionAttribute(LoginVO.SESSION_KEY) LoginVO loginVO,
                               @RequestParam("cmplId") long cmplId,
                               @RequestParam("toStatus") String toStatus,
                               @RequestParam(value = "procText", required = false) String procText,
                               RedirectAttributes redirect) {
        complaintService.changeStatus(cmplId, toStatus, procText, loginVO.getUserId());
        redirect.addFlashAttribute("msg", "처리 상태가 변경되었습니다.");
        return "redirect:/admin/complaint/view.do?cmplId=" + cmplId;
    }

    @GetMapping("/excel.do")
    public void excel(HttpServletResponse response) throws IOException {
        complaintExcelWriter.write(complaintService.selectComplaintListForExcel(), response);
    }
}
