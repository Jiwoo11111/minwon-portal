package egovframework.cmpl.file.service;

import java.io.File;
import java.util.List;

import org.springframework.web.multipart.MultipartFile;

public interface FileService {

    /** 확장자/용량/개수 검증만 (저장 전에 먼저 호출해 부모 데이터 INSERT 전에 걸러낸다) */
    void validateFiles(List<MultipartFile> files, int alreadyAttachedCnt);

    /** 검증 후 디스크 저장 + TB_FILE INSERT. 트랜잭션이 롤백되면 디스크 파일도 지운다. */
    List<FileVO> saveFiles(String refType, long refId, List<MultipartFile> files, String userId);

    List<FileVO> selectFileList(String refType, long refId);

    FileVO selectFile(long fileId);

    /** 논리 삭제 (refType/refId 가 일치하는 파일만) */
    void deleteFiles(String refType, long refId, List<Long> fileIds);

    /** 실제 파일 위치. 저장 폴더 밖을 가리키면 예외 (경로 조작 방지) */
    File getPhysicalFile(FileVO fileVO);

    boolean isAllowedExtension(String fileName);
}
