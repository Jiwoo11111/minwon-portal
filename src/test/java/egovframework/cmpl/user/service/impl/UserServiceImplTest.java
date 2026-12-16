package egovframework.cmpl.user.service.impl;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotEquals;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertTrue;
import static org.junit.Assert.fail;

import javax.annotation.Resource;
import javax.sql.DataSource;

import org.junit.Before;
import org.junit.Test;
import org.springframework.jdbc.core.JdbcTemplate;

import egovframework.cmpl.AbstractSpringTest;
import egovframework.cmpl.cmm.exception.BizException;
import egovframework.cmpl.cmm.vo.LoginVO;
import egovframework.cmpl.user.service.UserService;
import egovframework.cmpl.user.service.UserVO;

public class UserServiceImplTest extends AbstractSpringTest {

    private static final String TEST_PW = "user1234!";   // data.sql 시드 계정 비밀번호

    @Resource(name = "userService")
    private UserService userService;

    @Resource(name = "dataSource")
    private DataSource dataSource;

    private JdbcTemplate jdbc;

    @Before
    public void setUp() {
        jdbc = new JdbcTemplate(dataSource);
        jdbc.update("UPDATE TB_USER SET LOCK_YN = 'N', LOGIN_FAIL_CNT = 0 WHERE USER_ID = 'user4'");
    }

    @Test
    public void 로그인_성공시_실패횟수_초기화() {
        jdbc.update("UPDATE TB_USER SET LOGIN_FAIL_CNT = 3 WHERE USER_ID = 'user4'");
        LoginVO vo = userService.login("user4", TEST_PW, "127.0.0.1");
        assertEquals("user4", vo.getUserId());
        assertEquals(Integer.valueOf(0), jdbc.queryForObject("SELECT LOGIN_FAIL_CNT FROM TB_USER WHERE USER_ID='user4'", Integer.class));
    }

    /** 실패 시 BizException 이 나도 실패 횟수는 커밋되어야 한다 (noRollbackFor) */
    @Test
    public void 비밀번호_5회_오류시_계정_잠금() {
        for (int i = 1; i <= UserService.MAX_LOGIN_FAIL; i++) {
            try {
                userService.login("user4", "wrong!pw1", "127.0.0.1");
                fail();
            } catch (BizException expected) {
                assertEquals(Integer.valueOf(i),
                        jdbc.queryForObject("SELECT LOGIN_FAIL_CNT FROM TB_USER WHERE USER_ID='user4'", Integer.class));
            }
        }
        assertEquals("Y", jdbc.queryForObject("SELECT LOCK_YN FROM TB_USER WHERE USER_ID='user4'", String.class));
        try {
            userService.login("user4", TEST_PW, "127.0.0.1");
            fail("잠긴 계정은 비밀번호가 맞아도 로그인 불가");
        } catch (BizException e) {
            assertTrue(e.getMessage().contains("잠겼습니다"));
        }
        userService.unlockUser("user4");
        assertNotNull(userService.login("user4", TEST_PW, "127.0.0.1"));
    }

    @Test
    public void 없는_아이디도_같은_문구로_응답() {
        try {
            userService.login("nobody", "whatever1!", "127.0.0.1");
            fail();
        } catch (BizException e) {
            assertTrue(e.getMessage().startsWith("아이디 또는 비밀번호가 올바르지 않습니다"));
        }
    }

    @Test
    public void 회원가입시_비밀번호는_해시로_저장되고_권한은_항상_USER() {
        UserVO vo = new UserVO();
        vo.setUserId("junittest");
        vo.setUserPw("Abcd1234!");
        vo.setUserPwConfirm("Abcd1234!");
        vo.setUserNm("테스트");
        vo.setAuthCd("ADMIN");   // 권한 상승 시도
        userService.join(vo);

        String saved = jdbc.queryForObject("SELECT USER_PW FROM TB_USER WHERE USER_ID='junittest'", String.class);
        assertNotEquals("Abcd1234!", saved);
        assertTrue(saved.startsWith("$2a$"));
        assertEquals("USER", jdbc.queryForObject("SELECT AUTH_CD FROM TB_USER WHERE USER_ID='junittest'", String.class));
        jdbc.update("DELETE FROM TB_LOGIN_LOG WHERE USER_ID='junittest'");
        jdbc.update("DELETE FROM TB_USER WHERE USER_ID='junittest'");
    }

    @Test(expected = BizException.class)
    public void 약한_비밀번호는_가입_불가() {
        UserVO vo = new UserVO();
        vo.setUserId("weakpw");
        vo.setUserPw("12345678");
        vo.setUserPwConfirm("12345678");
        vo.setUserNm("테스트");
        userService.join(vo);
    }
}
