package egovframework.cmpl.cmm.filter;

import java.io.IOException;

import javax.servlet.Filter;
import javax.servlet.FilterChain;
import javax.servlet.ServletException;
import javax.servlet.ServletRequest;
import javax.servlet.ServletResponse;
import javax.servlet.http.HttpServletResponse;

/** 보안 관련 응답 헤더 일괄 추가 */
public class SecurityHeaderFilter implements Filter {

    @Override
    public void doFilter(ServletRequest req, ServletResponse res, FilterChain chain) throws IOException, ServletException {
        HttpServletResponse response = (HttpServletResponse) res;
        response.setHeader("X-Frame-Options", "SAMEORIGIN");        // 클릭재킹 방지
        response.setHeader("X-Content-Type-Options", "nosniff");    // MIME 스니핑 방지
        response.setHeader("Referrer-Policy", "same-origin");
        chain.doFilter(req, res);
    }
}
