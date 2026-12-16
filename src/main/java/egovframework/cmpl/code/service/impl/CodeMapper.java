package egovframework.cmpl.code.service.impl;

import java.util.List;

import org.apache.ibatis.annotations.Param;
import org.egovframe.rte.psl.dataaccess.mapper.Mapper;

import egovframework.cmpl.code.service.CodeGroupVO;
import egovframework.cmpl.code.service.CodeVO;

@Mapper("codeMapper")
public interface CodeMapper {

    List<CodeGroupVO> selectCodeGroupList();

    CodeGroupVO selectCodeGroup(String groupCd);

    List<CodeVO> selectCodeList(@Param("groupCd") String groupCd, @Param("useOnly") boolean useOnly);

    CodeVO selectCode(@Param("groupCd") String groupCd, @Param("code") String code);

    int insertCodeGroup(CodeGroupVO vo);

    int updateCodeGroup(CodeGroupVO vo);

    int insertCode(CodeVO vo);

    int updateCode(CodeVO vo);
}
