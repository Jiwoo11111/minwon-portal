package egovframework.cmpl.code.service.impl;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import javax.annotation.Resource;

import org.egovframe.rte.fdl.cmmn.EgovAbstractServiceImpl;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import egovframework.cmpl.cmm.exception.BizException;
import egovframework.cmpl.code.service.CodeGroupVO;
import egovframework.cmpl.code.service.CodeService;
import egovframework.cmpl.code.service.CodeVO;

@Service("codeService")
public class CodeServiceImpl extends EgovAbstractServiceImpl implements CodeService {

    private static final String CODE_PATTERN = "^[A-Z0-9_]{1,20}$";

    @Resource(name = "codeMapper")
    private CodeMapper codeMapper;

    @Override
    public List<CodeGroupVO> selectCodeGroupList() {
        return codeMapper.selectCodeGroupList();
    }

    @Override
    public CodeGroupVO selectCodeGroup(String groupCd) {
        return codeMapper.selectCodeGroup(groupCd);
    }

    @Override
    public List<CodeVO> selectCodeList(String groupCd) {
        return codeMapper.selectCodeList(groupCd, false);
    }

    @Override
    public List<CodeVO> selectUseCodeList(String groupCd) {
        return codeMapper.selectCodeList(groupCd, true);
    }

    @Override
    public Map<String, String> selectCodeNameMap(String groupCd) {
        Map<String, String> map = new LinkedHashMap<>();
        for (CodeVO c : codeMapper.selectCodeList(groupCd, false)) {
            map.put(c.getCode(), c.getCodeNm());
        }
        return map;
    }

    @Override
    @Transactional
    public void insertCodeGroup(CodeGroupVO vo) {
        vo.setGroupCd(upper(vo.getGroupCd()));
        if (!vo.getGroupCd().matches(CODE_PATTERN)) {
            throw new BizException("코드그룹은 영문 대문자, 숫자, _ 로 20자 이내여야 합니다.");
        }
        requireText(vo.getGroupNm(), "코드그룹명");
        if (codeMapper.selectCodeGroup(vo.getGroupCd()) != null) {
            throw new BizException("이미 등록된 코드그룹입니다: " + vo.getGroupCd());
        }
        codeMapper.insertCodeGroup(vo);
    }

    @Override
    @Transactional
    public void updateCodeGroup(CodeGroupVO vo) {
        requireText(vo.getGroupNm(), "코드그룹명");
        if (codeMapper.updateCodeGroup(vo) == 0) {
            throw new BizException("수정할 코드그룹이 없습니다.");
        }
    }

    @Override
    @Transactional
    public void insertCode(CodeVO vo) {
        vo.setCode(upper(vo.getCode()));
        if (!vo.getCode().matches(CODE_PATTERN)) {
            throw new BizException("코드는 영문 대문자, 숫자, _ 로 20자 이내여야 합니다.");
        }
        requireText(vo.getCodeNm(), "코드명");
        if (codeMapper.selectCodeGroup(vo.getGroupCd()) == null) {
            throw new BizException("존재하지 않는 코드그룹입니다.");
        }
        if (codeMapper.selectCode(vo.getGroupCd(), vo.getCode()) != null) {
            throw new BizException("이미 등록된 코드입니다: " + vo.getCode());
        }
        codeMapper.insertCode(vo);
    }

    @Override
    @Transactional
    public void updateCode(CodeVO vo) {
        requireText(vo.getCodeNm(), "코드명");
        if (codeMapper.updateCode(vo) == 0) {
            throw new BizException("수정할 코드가 없습니다.");
        }
    }

    private static String upper(String s) {
        return s == null ? "" : s.trim().toUpperCase();
    }

    private static void requireText(String s, String label) {
        if (s == null || s.trim().isEmpty()) {
            throw new BizException(label + "을(를) 입력해 주세요.");
        }
        if (s.length() > 100) {
            throw new BizException(label + "은(는) 100자 이내로 입력해 주세요.");
        }
    }
}
