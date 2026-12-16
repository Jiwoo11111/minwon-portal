package egovframework.cmpl.code.web;

import javax.annotation.Resource;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.SessionAttribute;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import egovframework.cmpl.cmm.vo.LoginVO;
import egovframework.cmpl.code.service.CodeGroupVO;
import egovframework.cmpl.code.service.CodeService;
import egovframework.cmpl.code.service.CodeVO;

/** 공통코드 관리 (관리자). 삭제 대신 사용여부(N)로 관리한다. */
@Controller
@RequestMapping("/admin/code")
public class CodeAdminController {

    @Resource(name = "codeService")
    private CodeService codeService;

    @GetMapping("/list.do")
    public String list(@RequestParam(value = "groupCd", required = false) String groupCd, Model model) {
        model.addAttribute("groupList", codeService.selectCodeGroupList());
        if (groupCd != null && !groupCd.isEmpty()) {
            model.addAttribute("group", codeService.selectCodeGroup(groupCd));
            model.addAttribute("codeList", codeService.selectCodeList(groupCd));
        }
        return "admin/code/list";
    }

    @PostMapping("/saveGroup.do")
    public String saveGroup(@SessionAttribute(LoginVO.SESSION_KEY) LoginVO loginVO,
                            @RequestParam("mode") String mode,
                            @RequestParam("groupCd") String groupCd,
                            @RequestParam("groupNm") String groupNm,
                            @RequestParam(value = "groupDc", required = false) String groupDc,
                            @RequestParam(value = "useYn", defaultValue = "Y") String useYn,
                            RedirectAttributes redirect) {
        CodeGroupVO vo = new CodeGroupVO();
        vo.setGroupCd(groupCd);
        vo.setGroupNm(groupNm);
        vo.setGroupDc(groupDc);
        vo.setUseYn(yn(useYn));
        if ("insert".equals(mode)) {
            vo.setRegId(loginVO.getUserId());
            codeService.insertCodeGroup(vo);
        } else {
            vo.setModId(loginVO.getUserId());
            codeService.updateCodeGroup(vo);
        }
        redirect.addFlashAttribute("msg", "코드그룹이 저장되었습니다.");
        redirect.addAttribute("groupCd", vo.getGroupCd());
        return "redirect:/admin/code/list.do";
    }

    @PostMapping("/saveCode.do")
    public String saveCode(@SessionAttribute(LoginVO.SESSION_KEY) LoginVO loginVO,
                           @RequestParam("mode") String mode,
                           @RequestParam("groupCd") String groupCd,
                           @RequestParam("code") String code,
                           @RequestParam("codeNm") String codeNm,
                           @RequestParam(value = "sortOrd", defaultValue = "0") int sortOrd,
                           @RequestParam(value = "useYn", defaultValue = "Y") String useYn,
                           RedirectAttributes redirect) {
        CodeVO vo = new CodeVO();
        vo.setGroupCd(groupCd);
        vo.setCode(code);
        vo.setCodeNm(codeNm);
        vo.setSortOrd(sortOrd);
        vo.setUseYn(yn(useYn));
        if ("insert".equals(mode)) {
            vo.setRegId(loginVO.getUserId());
            codeService.insertCode(vo);
        } else {
            vo.setModId(loginVO.getUserId());
            codeService.updateCode(vo);
        }
        redirect.addFlashAttribute("msg", "코드가 저장되었습니다.");
        redirect.addAttribute("groupCd", groupCd);
        return "redirect:/admin/code/list.do";
    }

    private static String yn(String v) {
        return "N".equals(v) ? "N" : "Y";
    }
}
