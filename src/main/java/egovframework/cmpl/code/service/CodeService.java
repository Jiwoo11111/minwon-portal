package egovframework.cmpl.code.service;

import java.util.List;
import java.util.Map;

public interface CodeService {

    /** 공통코드 그룹 */
    String GROUP_CMPL_TYPE = "CMPL_TYPE";
    String GROUP_CMPL_STATUS = "CMPL_STATUS";
    String GROUP_AUTH = "AUTH";

    List<CodeGroupVO> selectCodeGroupList();

    CodeGroupVO selectCodeGroup(String groupCd);

    /** 관리화면용: 사용여부와 관계없이 전체 */
    List<CodeVO> selectCodeList(String groupCd);

    /** 셀렉트박스용: 사용(Y) 코드만 정렬순서대로 */
    List<CodeVO> selectUseCodeList(String groupCd);

    /** 코드 → 코드명 (목록 표시용) */
    Map<String, String> selectCodeNameMap(String groupCd);

    void insertCodeGroup(CodeGroupVO vo);

    void updateCodeGroup(CodeGroupVO vo);

    void insertCode(CodeVO vo);

    void updateCode(CodeVO vo);
}
