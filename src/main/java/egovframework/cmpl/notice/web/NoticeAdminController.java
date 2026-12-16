package egovframework.cmpl.notice.web;

import java.util.List;

import javax.annotation.Resource;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.SessionAttribute;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import egovframework.cmpl.cmm.vo.LoginVO;
import egovframework.cmpl.file.service.FileService;
import egovframework.cmpl.file.service.FileVO;
import egovframework.cmpl.notice.service.NoticeService;
import egovframework.cmpl.notice.service.NoticeVO;

/** 공지사항 등록/수정/삭제 (관리자) */
@Controller
@RequestMapping("/admin/notice")
public class NoticeAdminController {

    @Resource(name = "noticeService")
    private NoticeService noticeService;

    @Resource(name = "fileService")
    private FileService fileService;

    @GetMapping("/form.do")
    public String form(@RequestParam(value = "noticeId", required = false) Long noticeId, Model model) {
        if (noticeId != null) {
            model.addAttribute("notice", noticeService.selectNotice(noticeId, false));
            model.addAttribute("fileList", fileService.selectFileList(FileVO.REF_NOTICE, noticeId));
        } else {
            model.addAttribute("notice", new NoticeVO());
        }
        return "notice/form";
    }

    @PostMapping("/insert.do")
    public String insert(@SessionAttribute(LoginVO.SESSION_KEY) LoginVO loginVO,
                         @RequestParam("title") String title,
                         @RequestParam("content") String content,
                         @RequestParam(value = "files", required = false) List<MultipartFile> files,
                         RedirectAttributes redirect) {
        NoticeVO vo = new NoticeVO();
        vo.setTitle(title);
        vo.setContent(content);
        vo.setRegId(loginVO.getUserId());
        long id = noticeService.insertNotice(vo, files);
        redirect.addFlashAttribute("msg", "공지사항이 등록되었습니다.");
        return "redirect:/notice/view.do?noticeId=" + id;
    }

    @PostMapping("/update.do")
    public String update(@SessionAttribute(LoginVO.SESSION_KEY) LoginVO loginVO,
                         @RequestParam("noticeId") long noticeId,
                         @RequestParam("title") String title,
                         @RequestParam("content") String content,
                         @RequestParam(value = "files", required = false) List<MultipartFile> files,
                         @RequestParam(value = "deleteFileIds", required = false) List<Long> deleteFileIds,
                         RedirectAttributes redirect) {
        NoticeVO vo = new NoticeVO();
        vo.setNoticeId(noticeId);
        vo.setTitle(title);
        vo.setContent(content);
        vo.setModId(loginVO.getUserId());
        noticeService.updateNotice(vo, files, deleteFileIds);
        redirect.addFlashAttribute("msg", "공지사항이 수정되었습니다.");
        return "redirect:/notice/view.do?noticeId=" + noticeId;
    }

    @PostMapping("/delete.do")
    public String delete(@SessionAttribute(LoginVO.SESSION_KEY) LoginVO loginVO,
                         @RequestParam("noticeId") long noticeId, RedirectAttributes redirect) {
        noticeService.deleteNotice(noticeId, loginVO.getUserId());
        redirect.addFlashAttribute("msg", "공지사항이 삭제되었습니다.");
        return "redirect:/notice/list.do";
    }
}
