package egovframework.cmpl.cmm.vo;

import java.io.Serializable;

/** 세션에 저장하는 로그인 사용자 정보 (비밀번호 등 민감정보는 담지 않는다) */
public class LoginVO implements Serializable {

    private static final long serialVersionUID = 1L;

    public static final String SESSION_KEY = "loginVO";
    public static final String AUTH_ADMIN = "ADMIN";

    private String userId;
    private String userNm;
    private String authCd;

    public LoginVO() {}

    public LoginVO(String userId, String userNm, String authCd) {
        this.userId = userId;
        this.userNm = userNm;
        this.authCd = authCd;
    }

    public boolean isAdmin() { return AUTH_ADMIN.equals(authCd); }

    public String getUserId() { return userId; }
    public void setUserId(String userId) { this.userId = userId; }
    public String getUserNm() { return userNm; }
    public void setUserNm(String userNm) { this.userNm = userNm; }
    public String getAuthCd() { return authCd; }
    public void setAuthCd(String authCd) { this.authCd = authCd; }
}
