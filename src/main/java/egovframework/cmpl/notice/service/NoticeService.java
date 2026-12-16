package egovframework.cmpl.notice.service;

import java.util.List;

import org.springframework.web.multipart.MultipartFile;

import egovframework.cmpl.cmm.vo.DefaultSearchVO;

public interface NoticeService {

    List<NoticeVO> selectNoticeList(DefaultSearchVO searchVO);

    int selectNoticeListCnt(DefaultSearchVO searchVO);

    List<NoticeVO> selectRecentNoticeList(int count);

    /** 상세 조회. increaseViewCnt=true 면 조회수 +1 */
    NoticeVO selectNotice(long noticeId, boolean increaseViewCnt);

    long insertNotice(NoticeVO vo, List<MultipartFile> files);

    void updateNotice(NoticeVO vo, List<MultipartFile> files, List<Long> deleteFileIds);

    void deleteNotice(long noticeId, String userId);
}
