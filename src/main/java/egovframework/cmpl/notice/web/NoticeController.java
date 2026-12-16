package egovframework.cmpl.notice.web;

import javax.annotation.Resource;

import org.egovframe.rte.ptl.mvc.tags.ui.pagination.PaginationInfo;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;

import egovframework.cmpl.cmm.util.PageUtil;
import egovframework.cmpl.cmm.vo.DefaultSearchVO;
import egovframework.cmpl.file.service.FileService;
import egovframework.cmpl.file.service.FileVO;
import egovframework.cmpl.notice.service.NoticeService;

/** 공지사항 조회 (비로그인 사용자도 가능) */
@Controller
@RequestMapping("/notice")
public class NoticeController {

    @Resource(name = "noticeService")
    private NoticeService noticeService;

    @Resource(name = "fileService")
    private FileService fileService;

    @GetMapping("/list.do")
    public String list(@ModelAttribute("searchVO") DefaultSearchVO searchVO, Model model) {
        PaginationInfo paginationInfo = PageUtil.paging(searchVO);
        paginationInfo.setTotalRecordCount(noticeService.selectNoticeListCnt(searchVO));
        model.addAttribute("resultList", noticeService.selectNoticeList(searchVO));
        model.addAttribute("paginationInfo", paginationInfo);
        return "notice/list";
    }

    @GetMapping("/view.do")
    public String view(@RequestParam("noticeId") long noticeId,
                       @ModelAttribute("searchVO") DefaultSearchVO searchVO, Model model) {
        model.addAttribute("notice", noticeService.selectNotice(noticeId, true));
        model.addAttribute("fileList", fileService.selectFileList(FileVO.REF_NOTICE, noticeId));
        return "notice/view";
    }
}
