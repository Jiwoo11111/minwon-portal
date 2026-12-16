package egovframework.cmpl.cmm.web;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.redirectedUrl;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.view;

import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.mock.web.MockHttpSession;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.ContextConfiguration;
import org.springframework.test.context.ContextHierarchy;
import org.springframework.test.context.junit4.SpringJUnit4ClassRunner;
import org.springframework.test.context.web.WebAppConfiguration;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.web.context.WebApplicationContext;

import egovframework.cmpl.cmm.interceptor.CsrfInterceptor;
import egovframework.cmpl.cmm.vo.LoginVO;

/** 인터셉터(로그인/관리자/CSRF)를 실제 dispatcher-servlet.xml 설정으로 검증 */
@RunWith(SpringJUnit4ClassRunner.class)
@WebAppConfiguration("src/main/webapp")
@ActiveProfiles("local")
@ContextHierarchy({
    @ContextConfiguration(locations = "classpath*:egovframework/spring/context-*.xml"),
    @ContextConfiguration(locations = "file:src/main/webapp/WEB-INF/config/egovframework/springmvc/dispatcher-servlet.xml")
})
public class WebSecurityTest {

    @Autowired
    private WebApplicationContext wac;

    private MockMvc mvc;

    @Before
    public void setUp() {
        mvc = MockMvcBuilders.webAppContextSetup(wac).build();
    }

    private static MockHttpSession session(String userId, String auth) {
        MockHttpSession s = new MockHttpSession();
        s.setAttribute(LoginVO.SESSION_KEY, new LoginVO(userId, "테스트", auth));
        s.setAttribute(CsrfInterceptor.SESSION_KEY, "test-token");
        return s;
    }

    @Test
    public void 비로그인은_로그인화면으로() throws Exception {
        mvc.perform(get("/complaint/myList.do"))
           .andExpect(status().is3xxRedirection())
           .andExpect(redirectedUrl("/login.do?returnUrl=%2Fcomplaint%2FmyList.do"));
    }

    @Test
    public void 공지사항은_비로그인도_조회() throws Exception {
        mvc.perform(get("/notice/list.do")).andExpect(status().isOk()).andExpect(view().name("notice/list"));
    }

    @Test
    public void 일반사용자는_관리자URL_403() throws Exception {
        mvc.perform(get("/admin/complaint/list.do").session(session("user1", "USER"))).andExpect(status().isForbidden());
    }

    @Test
    public void 관리자는_관리자URL_접근() throws Exception {
        mvc.perform(get("/admin/complaint/list.do").session(session("admin", "ADMIN"))).andExpect(status().isOk());
    }

    @Test
    public void CSRF_토큰_없으면_403() throws Exception {
        mvc.perform(post("/complaint/cancel.do").param("cmplId", "1").session(session("user1", "USER")))
           .andExpect(status().isForbidden());
    }

    @Test
    public void CSRF_토큰이_틀려도_403() throws Exception {
        mvc.perform(post("/complaint/cancel.do").param("cmplId", "1").param("_csrf", "wrong").session(session("user1", "USER")))
           .andExpect(status().isForbidden());
    }

    @Test
    public void 남의_민원_조회_403() throws Exception {
        // 시드 데이터에서 user1 이 아닌 사람의 민원을 하나 골라 조회
        mvc.perform(get("/complaint/view.do").param("cmplId", "1").session(session("nobody", "USER")))
           .andExpect(status().isForbidden())
           .andExpect(view().name("cmm/error"));
    }
}
