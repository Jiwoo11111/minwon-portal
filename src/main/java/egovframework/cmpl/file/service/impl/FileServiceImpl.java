package egovframework.cmpl.file.service.impl;

import java.io.File;
import java.io.IOException;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Date;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;
import java.util.UUID;

import javax.annotation.Resource;

import org.egovframe.rte.fdl.cmmn.EgovAbstractServiceImpl;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.transaction.support.TransactionSynchronization;
import org.springframework.transaction.support.TransactionSynchronizationManager;
import org.springframework.web.multipart.MultipartFile;

import egovframework.cmpl.cmm.exception.BizException;
import egovframework.cmpl.file.service.FileService;
import egovframework.cmpl.file.service.FileVO;

@Service("fileService")
public class FileServiceImpl extends EgovAbstractServiceImpl implements FileService {

    @Resource(name = "fileMapper")
    private FileMapper fileMapper;

    @Value("${Globals.fileStorePath}")
    private String storePath;

    @Value("${Globals.fileAllowExt}")
    private String allowExt;

    @Value("${Globals.fileMaxSize}")
    private long maxSize;

    @Value("${Globals.fileMaxCount}")
    private int maxCount;

    private Set<String> allowExtSet() {
        return new HashSet<>(Arrays.asList(allowExt.toLowerCase(Locale.ROOT).split("\\s*,\\s*")));
    }

    @Override
    public boolean isAllowedExtension(String fileName) {
        String ext = extensionOf(fileName);
        return !ext.isEmpty() && allowExtSet().contains(ext);
    }

    @Override
    public void validateFiles(List<MultipartFile> files, int alreadyAttachedCnt) {
        List<MultipartFile> list = nonEmpty(files);
        if (list.size() + alreadyAttachedCnt > maxCount) {
            throw new BizException("첨부파일은 최대 " + maxCount + "개까지 등록할 수 있습니다.");
        }
        for (MultipartFile f : list) {
            String name = cleanFileName(f.getOriginalFilename());
            if (!isAllowedExtension(name)) {
                throw new BizException("첨부할 수 없는 파일 형식입니다: " + name
                        + "\n(허용: " + allowExt + ")");
            }
            if (f.getSize() > maxSize) {
                throw new BizException("파일 크기는 " + (maxSize / 1024 / 1024) + "MB 이하만 가능합니다: " + name);
            }
        }
    }

    @Override
    @Transactional
    public List<FileVO> saveFiles(String refType, long refId, List<MultipartFile> files, String userId) {
        List<MultipartFile> list = nonEmpty(files);
        List<FileVO> saved = new ArrayList<>();
        if (list.isEmpty()) {
            return saved;
        }
        validateFiles(list, selectFileList(refType, refId).size());

        String subDir = new SimpleDateFormat("yyyy/MM").format(new Date());
        File dir = new File(storePath, subDir);
        if (!dir.exists() && !dir.mkdirs()) {
            throw new IllegalStateException("업로드 폴더를 만들 수 없습니다: " + dir);
        }

        final List<File> written = new ArrayList<>();
        // DB 작업이 롤백되면 디스크에 쓴 파일도 지워 고아 파일이 남지 않게 한다
        if (TransactionSynchronizationManager.isSynchronizationActive()) {
            TransactionSynchronizationManager.registerSynchronization(new TransactionSynchronization() {
                @Override
                public void afterCompletion(int status) {
                    if (status != STATUS_COMMITTED) {
                        for (File w : written) {
                            if (!w.delete()) {
                                egovLogger.warn("롤백 후 파일 삭제 실패: {}", w);
                            }
                        }
                    }
                }
            });
        }

        for (MultipartFile f : list) {
            String orgName = cleanFileName(f.getOriginalFilename());
            // 저장 파일명은 UUID (확장자도 붙이지 않음 → 업로드한 파일이 서버에서 실행될 여지 제거)
            String saveName = UUID.randomUUID().toString().replace("-", "");
            File target = new File(dir, saveName);
            try {
                f.transferTo(target);
            } catch (IOException e) {
                throw new IllegalStateException("파일 저장 실패: " + orgName, e);
            }
            written.add(target);

            FileVO vo = new FileVO();
            vo.setRefType(refType);
            vo.setRefId(refId);
            vo.setOrgFileNm(orgName);
            vo.setSaveFileNm(saveName);
            vo.setFilePath(subDir);
            vo.setFileExt(extensionOf(orgName));
            vo.setFileSize(f.getSize());
            vo.setRegId(userId);
            fileMapper.insertFile(vo);
            saved.add(vo);
        }
        return saved;
    }

    @Override
    public List<FileVO> selectFileList(String refType, long refId) {
        return fileMapper.selectFileList(refType, refId);
    }

    @Override
    public FileVO selectFile(long fileId) {
        return fileMapper.selectFile(fileId);
    }

    @Override
    @Transactional
    public void deleteFiles(String refType, long refId, List<Long> fileIds) {
        if (fileIds == null) {
            return;
        }
        for (Long id : fileIds) {
            if (id != null) {
                fileMapper.deleteFile(refType, refId, id);
            }
        }
    }

    @Override
    public File getPhysicalFile(FileVO fileVO) {
        try {
            File base = new File(storePath).getCanonicalFile();
            File f = new File(new File(base, fileVO.getFilePath()), fileVO.getSaveFileNm()).getCanonicalFile();
            if (!f.toPath().startsWith(base.toPath())) {
                throw new SecurityException("허용되지 않은 파일 경로");
            }
            return f;
        } catch (IOException e) {
            throw new IllegalStateException(e);
        }
    }

    private static List<MultipartFile> nonEmpty(List<MultipartFile> files) {
        List<MultipartFile> list = new ArrayList<>();
        if (files != null) {
            for (MultipartFile f : files) {
                if (f != null && !f.isEmpty()) {
                    list.add(f);
                }
            }
        }
        return list;
    }

    /** 브라우저에 따라 전체 경로(C:\...\a.hwp)가 올 수 있어 파일명만 남긴다 */
    static String cleanFileName(String name) {
        if (name == null) {
            return "";
        }
        String n = name.replace('\\', '/');
        n = n.substring(n.lastIndexOf('/') + 1).replaceAll("[\\r\\n\"]", "").trim();
        return n.length() > 200 ? n.substring(n.length() - 200) : n;
    }

    static String extensionOf(String name) {
        if (name == null) {
            return "";
        }
        int dot = name.lastIndexOf('.');
        return (dot < 0 || dot == name.length() - 1) ? "" : name.substring(dot + 1).toLowerCase(Locale.ROOT);
    }
}
