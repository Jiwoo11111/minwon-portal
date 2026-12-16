package egovframework.cmpl.file.service.impl;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;
import static org.junit.Assert.fail;

import java.io.File;
import java.util.Arrays;
import java.util.List;

import javax.annotation.Resource;

import org.junit.Test;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.web.multipart.MultipartFile;

import egovframework.cmpl.AbstractSpringTest;
import egovframework.cmpl.cmm.exception.BizException;
import egovframework.cmpl.file.service.FileService;
import egovframework.cmpl.file.service.FileVO;

public class FileServiceImplTest extends AbstractSpringTest {

    @Resource(name = "fileService")
    private FileService fileService;

    private static MultipartFile file(String name, int size) {
        return new MockMultipartFile("files", name, "application/octet-stream", new byte[size]);
    }

    @Test
    public void 확장자_화이트리스트() {
        assertTrue(fileService.isAllowedExtension("민원.hwp"));
        assertTrue(fileService.isAllowedExtension("PHOTO.JPG"));
        assertFalse(fileService.isAllowedExtension("shell.jsp"));
        assertFalse(fileService.isAllowedExtension("run.exe"));
        assertFalse(fileService.isAllowedExtension("noext"));
        assertFalse(fileService.isAllowedExtension("trick.pdf."));
        assertFalse(fileService.isAllowedExtension("shell.png.jsp"));
    }

    @Test
    public void 파일명_정리() {
        assertEquals("a.hwp", FileServiceImpl.cleanFileName("C:\\Users\\me\\a.hwp"));
        assertEquals("passwd", FileServiceImpl.cleanFileName("../../etc/passwd"));
        assertEquals("hwp", FileServiceImpl.extensionOf("문서.HWP"));
    }

    @Test(expected = BizException.class)
    public void 용량_초과() {
        fileService.validateFiles(Arrays.asList(file("big.pdf", 10 * 1024 * 1024 + 1)), 0);
    }

    @Test(expected = BizException.class)
    public void 개수_초과() {
        fileService.validateFiles(Arrays.asList(file("1.pdf", 1), file("2.pdf", 1), file("3.pdf", 1), file("4.pdf", 1)), 0);
    }

    @Test
    public void 저장파일명은_UUID이고_웹루트_밖에_저장() {
        List<FileVO> saved = fileService.saveFiles(FileVO.REF_NOTICE, 1L,
                Arrays.asList(file("공지 첨부.pdf", 100)), "admin");
        assertEquals(1, saved.size());
        FileVO vo = saved.get(0);
        assertTrue(vo.getSaveFileNm().matches("[0-9a-f]{32}"));   // 확장자 없음
        assertEquals("공지 첨부.pdf", vo.getOrgFileNm());
        File f = fileService.getPhysicalFile(fileService.selectFile(vo.getFileId()));
        assertTrue(f.isFile());
        assertEquals(100, f.length());
    }

    @Test
    public void DB_경로값이_조작되어도_저장폴더_밖은_읽지_않는다() {
        FileVO evil = new FileVO();
        evil.setFilePath("../../..");
        evil.setSaveFileNm("etc/passwd");
        try {
            fileService.getPhysicalFile(evil);
            fail();
        } catch (SecurityException expected) {
            // OK
        }
    }
}
