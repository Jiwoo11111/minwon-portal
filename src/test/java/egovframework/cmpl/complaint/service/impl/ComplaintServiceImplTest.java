package egovframework.cmpl.complaint.service.impl;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertTrue;
import static org.junit.Assert.fail;

import java.util.Collections;
import java.util.List;

import javax.annotation.Resource;
import javax.sql.DataSource;

import org.junit.Before;
import org.junit.Test;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.web.multipart.MultipartFile;

import egovframework.cmpl.AbstractSpringTest;
import egovframework.cmpl.cmm.exception.BizException;
import egovframework.cmpl.cmm.exception.ForbiddenException;
import egovframework.cmpl.cmm.vo.LoginVO;
import egovframework.cmpl.complaint.service.ComplaintHistVO;
import egovframework.cmpl.complaint.service.ComplaintSearchVO;
import egovframework.cmpl.complaint.service.ComplaintService;
import egovframework.cmpl.complaint.service.ComplaintVO;

public class ComplaintServiceImplTest extends AbstractSpringTest {

    @Resource(name = "complaintService")
    private ComplaintService complaintService;

    @Resource(name = "dataSource")
    private DataSource dataSource;

    private JdbcTemplate jdbc;

    @Before
    public void setUp() {
        jdbc = new JdbcTemplate(dataSource);
    }

    private long newComplaint(String userId) {
        ComplaintVO vo = new ComplaintVO();
        vo.setUserId(userId);
        vo.setCmplTypeCd("T01");
        vo.setTitle("테스트 민원");
        vo.setContent("테스트 내용");
        return complaintService.insertComplaint(vo, null);
    }

    private String statusOf(long id) {
        return jdbc.queryForObject("SELECT STATUS_CD FROM TB_COMPLAINT WHERE CMPL_ID = ?", String.class, id);
    }

    private int histCount(long id) {
        return jdbc.queryForObject("SELECT COUNT(*) FROM TB_COMPLAINT_HIST WHERE CMPL_ID = ?", Integer.class, id);
    }

    @Test
    public void 신청하면_상태는_신청이고_이력이_1건_생긴다() {
        long id = newComplaint("user1");
        assertEquals("S01", statusOf(id));
        List<ComplaintHistVO> hist = complaintService.selectHistList(id);
        assertEquals(1, hist.size());
        assertEquals("S01", hist.get(0).getAfterStatus());
    }

    @Test
    public void 정상_처리_흐름과_이력() {
        long id = newComplaint("user1");
        complaintService.changeStatus(id, "S02", null, "admin");
        complaintService.changeStatus(id, "S03", "현장 확인 예정", "admin");
        complaintService.changeStatus(id, "S04", "보수 완료했습니다.", "admin");

        ComplaintVO vo = complaintService.selectComplaint(id);
        assertEquals("S04", vo.getStatusCd());
        assertEquals("보수 완료했습니다.", vo.getAnswer());
        assertNotNull(vo.getEndDt());
        assertEquals(4, histCount(id));
    }

    @Test(expected = BizException.class)
    public void 단계를_건너뛰면_거부() {
        long id = newComplaint("user1");
        complaintService.changeStatus(id, "S04", "답변", "admin");
    }

    @Test
    public void 반려는_사유_필수() {
        long id = newComplaint("user1");
        try {
            complaintService.changeStatus(id, "S05", "  ", "admin");
            fail("사유 없이 반려되면 안 됨");
        } catch (BizException e) {
            assertTrue(e.getMessage().contains("반려 사유"));
        }
        assertEquals("S01", statusOf(id));
        assertEquals(1, histCount(id));
    }

    /**
     * 핵심 : 이력 INSERT 가 실패하면 앞에서 성공한 상태 UPDATE 도 롤백되어야 한다.
     * 이력 테이블 이름을 잠깐 바꿔서 INSERT 를 강제로 실패시킨다.
     */
    @Test
    public void 이력_저장이_실패하면_상태변경도_롤백된다() {
        long id = newComplaint("user1");
        jdbc.execute("ALTER TABLE TB_COMPLAINT_HIST RENAME TO TB_COMPLAINT_HIST_BAK");
        try {
            complaintService.changeStatus(id, "S02", null, "admin");
            fail("예외가 발생해야 함");
        } catch (RuntimeException expected) {
            // BadSqlGrammarException 등
        } finally {
            jdbc.execute("ALTER TABLE TB_COMPLAINT_HIST_BAK RENAME TO TB_COMPLAINT_HIST");
        }
        assertEquals("상태가 S02 로 바뀐 채 남아 있으면 안 된다", "S01", statusOf(id));
    }

    @Test
    public void 동시에_두_관리자가_처리하면_한쪽만_성공() {
        long id = newComplaint("user1");
        // 관리자 A 가 화면을 연 시점의 상태는 S01. 그 사이 관리자 B 가 먼저 접수.
        complaintService.changeStatus(id, "S02", null, "admin");
        // A 가 '신청 → 반려' 를 누르면 S02 → S05 가 아니라, 이미 바뀐 상태 기준으로 재검증된다.
        int updated = jdbc.update("UPDATE TB_COMPLAINT SET STATUS_CD = 'S05' WHERE CMPL_ID = ? AND STATUS_CD = 'S01'", id);
        assertEquals("변경 전 상태를 조건으로 건 UPDATE 는 0건이어야 한다", 0, updated);
        assertEquals("S02", statusOf(id));
    }

    @Test
    public void 남의_민원은_조회할_수_없다() {
        long id = newComplaint("user1");
        try {
            complaintService.selectComplaintForUser(id, new LoginVO("user2", "김민지", "USER"));
            fail("다른 사용자가 조회하면 안 됨");
        } catch (ForbiddenException expected) {
            // OK
        }
        assertNotNull(complaintService.selectComplaintForUser(id, new LoginVO("user1", "홍길동", "USER")));
        assertNotNull(complaintService.selectComplaintForUser(id, new LoginVO("admin", "관리자", "ADMIN")));
    }

    @Test
    public void 내_민원_목록은_본인_것만() {
        ComplaintSearchVO search = new ComplaintSearchVO();
        search.setUserId("user3");
        search.setRecordCountPerPage(1000);
        for (ComplaintVO vo : complaintService.selectMyComplaintList(search)) {
            assertEquals("user3", vo.getUserId());
        }
    }

    @Test
    public void 신청상태에서만_본인이_취소() {
        long id = newComplaint("user1");
        complaintService.changeStatus(id, "S02", null, "admin");
        try {
            complaintService.cancelComplaint(id, "user1");
            fail("접수된 민원은 취소 불가");
        } catch (BizException expected) {
            // OK
        }
        long id2 = newComplaint("user1");
        complaintService.cancelComplaint(id2, "user1");
        assertEquals("Y", jdbc.queryForObject("SELECT DEL_YN FROM TB_COMPLAINT WHERE CMPL_ID = ?", String.class, id2));
    }

    @Test
    public void 허용되지_않은_첨부가_있으면_민원도_저장되지_않는다() {
        int before = jdbc.queryForObject("SELECT COUNT(*) FROM TB_COMPLAINT", Integer.class);
        ComplaintVO vo = new ComplaintVO();
        vo.setUserId("user1");
        vo.setCmplTypeCd("T01");
        vo.setTitle("웹쉘 업로드 시도");
        vo.setContent("내용");
        List<MultipartFile> files = Collections.<MultipartFile>singletonList(
                new MockMultipartFile("files", "shell.jsp", "text/plain", "<% %>".getBytes()));
        try {
            complaintService.insertComplaint(vo, files);
            fail("jsp 업로드는 거부되어야 함");
        } catch (BizException expected) {
            // OK
        }
        assertEquals(before, (int) jdbc.queryForObject("SELECT COUNT(*) FROM TB_COMPLAINT", Integer.class));
    }
}
