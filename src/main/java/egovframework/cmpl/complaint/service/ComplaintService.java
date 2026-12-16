package egovframework.cmpl.complaint.service;

import java.util.List;
import java.util.Map;

import org.springframework.web.multipart.MultipartFile;

import egovframework.cmpl.cmm.vo.LoginVO;

public interface ComplaintService {

    /* ===== 사용자 ===== */
    long insertComplaint(ComplaintVO vo, List<MultipartFile> files);

    List<ComplaintVO> selectMyComplaintList(ComplaintSearchVO searchVO);

    int selectMyComplaintListCnt(ComplaintSearchVO searchVO);

    /** 본인 민원이 아니면 ForbiddenException (관리자는 모두 조회 가능) */
    ComplaintVO selectComplaintForUser(long cmplId, LoginVO loginVO);

    /** 신청(S01) 상태에서만 본인이 취소 가능 */
    void cancelComplaint(long cmplId, String userId);

    /** 상태별 건수 (메인 화면 요약) */
    Map<String, Integer> selectMyStatusCount(String userId);

    /* ===== 관리자 ===== */
    List<ComplaintVO> selectComplaintList(ComplaintSearchVO searchVO);

    int selectComplaintListCnt(ComplaintSearchVO searchVO);

    ComplaintVO selectComplaint(long cmplId);

    List<ComplaintHistVO> selectHistList(long cmplId);

    /**
     * 상태 변경 + 이력 저장 (하나의 트랜잭션).
     * @param procText 완료: 답변 / 반려: 반려사유(필수) / 그 외: 처리메모(선택)
     */
    void changeStatus(long cmplId, String toStatus, String procText, String adminId);

    /** 엑셀 다운로드용 전체 목록 */
    List<ComplaintVO> selectComplaintListForExcel();
}
