package egovframework.cmpl.notice.service.impl;

import java.util.List;

import org.apache.ibatis.annotations.Param;
import org.egovframe.rte.psl.dataaccess.mapper.Mapper;

import egovframework.cmpl.cmm.vo.DefaultSearchVO;
import egovframework.cmpl.notice.service.NoticeVO;

@Mapper("noticeMapper")
public interface NoticeMapper {

    List<NoticeVO> selectNoticeList(DefaultSearchVO searchVO);

    int selectNoticeListCnt(DefaultSearchVO searchVO);

    List<NoticeVO> selectRecentNoticeList(int count);

    NoticeVO selectNotice(long noticeId);

    int updateViewCnt(long noticeId);

    int insertNotice(NoticeVO vo);

    int updateNotice(NoticeVO vo);

    int deleteNotice(@Param("noticeId") long noticeId, @Param("modId") String modId);
}
