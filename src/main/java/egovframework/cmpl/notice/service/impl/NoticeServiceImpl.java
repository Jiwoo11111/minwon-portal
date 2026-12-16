package egovframework.cmpl.notice.service.impl;

import java.util.List;

import javax.annotation.Resource;

import org.egovframe.rte.fdl.cmmn.EgovAbstractServiceImpl;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import egovframework.cmpl.cmm.exception.BizException;
import egovframework.cmpl.cmm.exception.NotFoundException;
import egovframework.cmpl.cmm.vo.DefaultSearchVO;
import egovframework.cmpl.file.service.FileService;
import egovframework.cmpl.file.service.FileVO;
import egovframework.cmpl.notice.service.NoticeService;
import egovframework.cmpl.notice.service.NoticeVO;

@Service("noticeService")
public class NoticeServiceImpl extends EgovAbstractServiceImpl implements NoticeService {

    @Resource(name = "noticeMapper")
    private NoticeMapper noticeMapper;

    @Resource(name = "fileService")
    private FileService fileService;

    @Override
    public List<NoticeVO> selectNoticeList(DefaultSearchVO searchVO) {
        return noticeMapper.selectNoticeList(searchVO);
    }

    @Override
    public int selectNoticeListCnt(DefaultSearchVO searchVO) {
        return noticeMapper.selectNoticeListCnt(searchVO);
    }

    @Override
    public List<NoticeVO> selectRecentNoticeList(int count) {
        return noticeMapper.selectRecentNoticeList(count);
    }

    @Override
    @Transactional
    public NoticeVO selectNotice(long noticeId, boolean increaseViewCnt) {
        NoticeVO vo = noticeMapper.selectNotice(noticeId);
        if (vo == null) {
            throw new NotFoundException("존재하지 않거나 삭제된 공지사항입니다.");
        }
        if (increaseViewCnt) {
            noticeMapper.updateViewCnt(noticeId);
            vo.setViewCnt(vo.getViewCnt() + 1);
        }
        return vo;
    }

    @Override
    @Transactional
    public long insertNotice(NoticeVO vo, List<MultipartFile> files) {
        validate(vo);
        fileService.validateFiles(files, 0);
        noticeMapper.insertNotice(vo);
        fileService.saveFiles(FileVO.REF_NOTICE, vo.getNoticeId(), files, vo.getRegId());
        return vo.getNoticeId();
    }

    @Override
    @Transactional
    public void updateNotice(NoticeVO vo, List<MultipartFile> files, List<Long> deleteFileIds) {
        validate(vo);
        if (noticeMapper.updateNotice(vo) == 0) {
            throw new NotFoundException("존재하지 않거나 삭제된 공지사항입니다.");
        }
        fileService.deleteFiles(FileVO.REF_NOTICE, vo.getNoticeId(), deleteFileIds);
        fileService.saveFiles(FileVO.REF_NOTICE, vo.getNoticeId(), files, vo.getModId());
    }

    @Override
    @Transactional
    public void deleteNotice(long noticeId, String userId) {
        // 논리 삭제 : 실수로 지워도 복구할 수 있고, 감사(이력) 추적이 가능하다
        if (noticeMapper.deleteNotice(noticeId, userId) == 0) {
            throw new NotFoundException("존재하지 않거나 이미 삭제된 공지사항입니다.");
        }
    }

    private void validate(NoticeVO vo) {
        if (vo.getTitle() == null || vo.getTitle().trim().isEmpty()) {
            throw new BizException("제목을 입력해 주세요.");
        }
        if (vo.getTitle().length() > 200) {
            throw new BizException("제목은 200자 이내로 입력해 주세요.");
        }
        if (vo.getContent() == null || vo.getContent().trim().isEmpty()) {
            throw new BizException("내용을 입력해 주세요.");
        }
        vo.setTitle(vo.getTitle().trim());
    }
}
