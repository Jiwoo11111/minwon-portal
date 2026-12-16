package egovframework.cmpl.complaint.service.impl;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import javax.annotation.Resource;

import org.egovframe.rte.fdl.cmmn.EgovAbstractServiceImpl;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import egovframework.cmpl.cmm.exception.BizException;
import egovframework.cmpl.cmm.exception.ForbiddenException;
import egovframework.cmpl.cmm.exception.NotFoundException;
import egovframework.cmpl.cmm.vo.LoginVO;
import egovframework.cmpl.code.service.CodeService;
import egovframework.cmpl.complaint.service.ComplaintHistVO;
import egovframework.cmpl.complaint.service.ComplaintSearchVO;
import egovframework.cmpl.complaint.service.ComplaintService;
import egovframework.cmpl.complaint.service.ComplaintStatus;
import egovframework.cmpl.complaint.service.ComplaintVO;
import egovframework.cmpl.file.service.FileService;
import egovframework.cmpl.file.service.FileVO;
import egovframework.cmpl.stat.service.StatVO;

@Service("complaintService")
public class ComplaintServiceImpl extends EgovAbstractServiceImpl implements ComplaintService {

    @Resource(name = "complaintMapper")
    private ComplaintMapper complaintMapper;

    @Resource(name = "fileService")
    private FileService fileService;

    @Resource(name = "codeService")
    private CodeService codeService;

    /**
     * 민원 신청 = 민원 INSERT + 최초 이력(S01) INSERT + 첨부파일 저장.
     * 셋 중 하나라도 실패하면 전부 롤백 (첨부만 빠진 민원, 이력 없는 민원이 생기지 않도록).
     */
    @Override
    @Transactional
    public long insertComplaint(ComplaintVO vo, List<MultipartFile> files) {
        if (!codeService.selectCodeNameMap(CodeService.GROUP_CMPL_TYPE).containsKey(vo.getCmplTypeCd())) {
            throw new BizException("민원 유형을 선택해 주세요.");
        }
        if (isBlank(vo.getTitle()) || vo.getTitle().length() > 200) {
            throw new BizException("제목을 200자 이내로 입력해 주세요.");
        }
        if (isBlank(vo.getContent()) || vo.getContent().length() > 4000) {
            throw new BizException("내용을 4000자 이내로 입력해 주세요.");
        }
        fileService.validateFiles(files, 0);

        vo.setTitle(vo.getTitle().trim());
        vo.setStatusCd(ComplaintStatus.APPLIED);
        complaintMapper.insertComplaint(vo);
        complaintMapper.insertHist(new ComplaintHistVO(vo.getCmplId(), null, ComplaintStatus.APPLIED, vo.getUserId(), "민원 신청"));
        fileService.saveFiles(FileVO.REF_COMPLAINT, vo.getCmplId(), files, vo.getUserId());
        return vo.getCmplId();
    }

    @Override
    public List<ComplaintVO> selectMyComplaintList(ComplaintSearchVO searchVO) {
        requireUserId(searchVO);
        return complaintMapper.selectComplaintList(searchVO);
    }

    @Override
    public int selectMyComplaintListCnt(ComplaintSearchVO searchVO) {
        requireUserId(searchVO);
        return complaintMapper.selectComplaintListCnt(searchVO);
    }

    @Override
    public ComplaintVO selectComplaintForUser(long cmplId, LoginVO loginVO) {
        ComplaintVO vo = selectComplaint(cmplId);
        // URL 의 번호만 바꿔서 남의 민원을 보는 것(IDOR) 차단
        if (!loginVO.isAdmin() && !loginVO.getUserId().equals(vo.getUserId())) {
            throw new ForbiddenException("본인이 신청한 민원만 조회할 수 있습니다. (민원번호 " + cmplId + ", 요청자 " + loginVO.getUserId() + ")");
        }
        return vo;
    }

    @Override
    @Transactional
    public void cancelComplaint(long cmplId, String userId) {
        ComplaintVO vo = selectComplaint(cmplId);
        if (!vo.getUserId().equals(userId)) {
            throw new ForbiddenException("본인이 신청한 민원만 취소할 수 있습니다.");
        }
        if (!ComplaintStatus.APPLIED.equals(vo.getStatusCd())) {
            throw new BizException("담당자가 접수한 민원은 취소할 수 없습니다.");
        }
        if (complaintMapper.cancelComplaint(cmplId, userId) == 0) {
            throw new BizException("이미 접수되었거나 취소된 민원입니다.");
        }
    }

    @Override
    public Map<String, Integer> selectMyStatusCount(String userId) {
        Map<String, Integer> map = new LinkedHashMap<>();
        for (StatVO s : complaintMapper.selectMyStatusCount(userId)) {
            map.put(s.getCode(), s.getCnt());
        }
        return map;
    }

    @Override
    public List<ComplaintVO> selectComplaintList(ComplaintSearchVO searchVO) {
        return complaintMapper.selectComplaintList(searchVO);
    }

    @Override
    public int selectComplaintListCnt(ComplaintSearchVO searchVO) {
        return complaintMapper.selectComplaintListCnt(searchVO);
    }

    @Override
    public ComplaintVO selectComplaint(long cmplId) {
        ComplaintVO vo = complaintMapper.selectComplaint(cmplId);
        if (vo == null) {
            throw new NotFoundException("존재하지 않거나 취소된 민원입니다.");
        }
        return vo;
    }

    @Override
    public List<ComplaintHistVO> selectHistList(long cmplId) {
        return complaintMapper.selectHistList(cmplId);
    }

    /*
     * 상태 변경과 이력 저장을 하나의 트랜잭션으로 묶는 이유
     *  - 상태만 바뀌고 이력이 안 남으면: "누가 언제 바꿨는지" 감사 추적이 불가능
     *  - 이력만 남고 상태가 안 바뀌면: 이력과 실제 상태가 서로 달라짐
     *  → 둘 다 성공하거나 둘 다 실패해야 데이터가 항상 일치한다.
     */
    @Override
    @Transactional
    public void changeStatus(long cmplId, String toStatus, String procText, String adminId) {
        ComplaintVO cur = selectComplaint(cmplId);
        String from = cur.getStatusCd();

        if (!ComplaintStatus.canChange(from, toStatus)) {
            throw new BizException("현재 상태에서는 선택한 상태로 변경할 수 없습니다.");
        }
        String text = procText == null ? "" : procText.trim();
        if (text.length() > 1000) {
            throw new BizException("처리 내용은 1000자 이내로 입력해 주세요.");
        }
        if (ComplaintStatus.REJECTED.equals(toStatus) && text.isEmpty()) {
            throw new BizException("반려 사유를 입력해 주세요.");
        }
        if (ComplaintStatus.COMPLETED.equals(toStatus) && text.isEmpty()) {
            throw new BizException("민원인에게 보낼 답변을 입력해 주세요.");
        }

        boolean finish = ComplaintStatus.isFinished(toStatus);
        int updated = complaintMapper.updateStatus(cmplId, from, toStatus, finish ? text : null, finish, adminId);
        if (updated == 0) {
            throw new BizException("다른 담당자가 먼저 처리한 민원입니다. 화면을 새로고침한 후 다시 확인해 주세요.");
        }

        String memo = text.isEmpty() ? defaultMemo(toStatus) : text;
        complaintMapper.insertHist(new ComplaintHistVO(cmplId, from, toStatus, adminId, memo));
    }

    @Override
    public List<ComplaintVO> selectComplaintListForExcel() {
        return complaintMapper.selectComplaintListForExcel();
    }

    private static String defaultMemo(String status) {
        switch (status) {
            case ComplaintStatus.RECEIVED: return "민원 접수";
            case ComplaintStatus.PROCESSING: return "처리 시작";
            default: return null;
        }
    }

    private static void requireUserId(ComplaintSearchVO searchVO) {
        if (isBlank(searchVO.getUserId())) {
            throw new IllegalArgumentException("userId 는 필수입니다.");
        }
    }

    private static boolean isBlank(String s) {
        return s == null || s.trim().isEmpty();
    }
}
