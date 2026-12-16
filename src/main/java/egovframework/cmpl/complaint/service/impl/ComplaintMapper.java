package egovframework.cmpl.complaint.service.impl;

import java.util.List;

import org.apache.ibatis.annotations.Param;
import org.egovframe.rte.psl.dataaccess.mapper.Mapper;

import egovframework.cmpl.complaint.service.ComplaintHistVO;
import egovframework.cmpl.complaint.service.ComplaintSearchVO;
import egovframework.cmpl.complaint.service.ComplaintVO;
import egovframework.cmpl.stat.service.StatVO;

@Mapper("complaintMapper")
public interface ComplaintMapper {

    int insertComplaint(ComplaintVO vo);

    List<ComplaintVO> selectComplaintList(ComplaintSearchVO searchVO);

    int selectComplaintListCnt(ComplaintSearchVO searchVO);

    ComplaintVO selectComplaint(long cmplId);

    /**
     * 상태 변경. WHERE 에 "변경 전 상태"를 함께 걸어 두 관리자가 동시에 처리해도
     * 한 명만 성공하게 한다 (낙관적 잠금). 반환값 0 = 이미 다른 사람이 바꿈.
     */
    int updateStatus(@Param("cmplId") long cmplId,
                     @Param("fromStatus") String fromStatus,
                     @Param("toStatus") String toStatus,
                     @Param("answer") String answer,
                     @Param("finish") boolean finish,
                     @Param("procId") String procId);

    int cancelComplaint(@Param("cmplId") long cmplId, @Param("userId") String userId);

    int insertHist(ComplaintHistVO vo);

    List<ComplaintHistVO> selectHistList(long cmplId);

    List<StatVO> selectMyStatusCount(String userId);

    List<ComplaintVO> selectComplaintListForExcel();
}
