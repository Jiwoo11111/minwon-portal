package egovframework.cmpl.file.web;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;

import javax.annotation.Resource;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;

import egovframework.cmpl.cmm.exception.ForbiddenException;
import egovframework.cmpl.cmm.exception.NotFoundException;
import egovframework.cmpl.cmm.util.DownloadUtil;
import egovframework.cmpl.cmm.util.SessionUtil;
import egovframework.cmpl.cmm.vo.LoginVO;
import egovframework.cmpl.complaint.service.ComplaintService;
import egovframework.cmpl.file.service.FileService;
import egovframework.cmpl.file.service.FileVO;

@Controller
public class FileController {

    private static final Logger LOGGER = LoggerFactory.getLogger(FileController.class);

    @Resource(name = "fileService")
    private FileService fileService;

    @Resource(name = "complaintService")
    private ComplaintService complaintService;

    /**
     * 파일 다운로드.
     * 경로나 파일명을 요청으로 받지 않고 FILE_ID 로만 조회한다 (../../etc/passwd 같은 경로 조작 차단).
     */
    @GetMapping("/file/download.do")
    public void download(@RequestParam("fileId") long fileId, HttpServletRequest request, HttpServletResponse response)
            throws IOException {
        FileVO fileVO = fileService.selectFile(fileId);
        if (fileVO == null) {
            throw new NotFoundException("파일을 찾을 수 없습니다.");
        }

        // 민원 첨부는 신청자 본인과 관리자만
        if (FileVO.REF_COMPLAINT.equals(fileVO.getRefType())) {
            LoginVO loginVO = SessionUtil.getLoginVO(request);
            if (loginVO == null) {
                throw new ForbiddenException("로그인이 필요합니다.");
            }
            complaintService.selectComplaintForUser(fileVO.getRefId(), loginVO);
        }

        File file = fileService.getPhysicalFile(fileVO);
        if (!file.isFile()) {
            LOGGER.error("DB 에는 있으나 디스크에 없는 파일 fileId={} path={}", fileId, file);
            throw new NotFoundException("파일을 찾을 수 없습니다.");
        }

        DownloadUtil.setAttachment(response, fileVO.getOrgFileNm(), file.length(), "application/octet-stream");
        Files.copy(file.toPath(), response.getOutputStream());
        response.flushBuffer();
    }
}
