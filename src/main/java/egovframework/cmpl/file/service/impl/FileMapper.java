package egovframework.cmpl.file.service.impl;

import java.util.List;

import org.apache.ibatis.annotations.Param;
import org.egovframe.rte.psl.dataaccess.mapper.Mapper;

import egovframework.cmpl.file.service.FileVO;

@Mapper("fileMapper")
public interface FileMapper {

    int insertFile(FileVO vo);

    List<FileVO> selectFileList(@Param("refType") String refType, @Param("refId") long refId);

    FileVO selectFile(long fileId);

    int deleteFile(@Param("refType") String refType, @Param("refId") long refId, @Param("fileId") long fileId);
}
