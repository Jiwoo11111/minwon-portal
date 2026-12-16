package egovframework.cmpl.user.service;

import java.io.Serializable;
import java.util.Date;

import egovframework.cmpl.cmm.util.MaskingUtil;

public class UserVO implements Serializable {

    private static final long serialVersionUID = 1L;

    private String userId;
    private String userPw;
    private String userPwConfirm;
    private String userNm;
    private String telNo;
    private String email;
    private String authCd;
    private int loginFailCnt;
    private String lockYn;
    private Date lastLoginDt;
    private Date regDt;

    /* 목록 화면용 마스킹 값 */
    public String getUserNmMasked() { return MaskingUtil.name(userNm); }
    public String getTelNoMasked() { return MaskingUtil.tel(telNo); }
    public String getEmailMasked() { return MaskingUtil.email(email); }

    public String getUserId() { return userId; }
    public void setUserId(String userId) { this.userId = userId; }
    public String getUserPw() { return userPw; }
    public void setUserPw(String userPw) { this.userPw = userPw; }
    public String getUserPwConfirm() { return userPwConfirm; }
    public void setUserPwConfirm(String userPwConfirm) { this.userPwConfirm = userPwConfirm; }
    public String getUserNm() { return userNm; }
    public void setUserNm(String userNm) { this.userNm = userNm; }
    public String getTelNo() { return telNo; }
    public void setTelNo(String telNo) { this.telNo = telNo; }
    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }
    public String getAuthCd() { return authCd; }
    public void setAuthCd(String authCd) { this.authCd = authCd; }
    public int getLoginFailCnt() { return loginFailCnt; }
    public void setLoginFailCnt(int loginFailCnt) { this.loginFailCnt = loginFailCnt; }
    public String getLockYn() { return lockYn; }
    public void setLockYn(String lockYn) { this.lockYn = lockYn; }
    public Date getLastLoginDt() { return lastLoginDt; }
    public void setLastLoginDt(Date lastLoginDt) { this.lastLoginDt = lastLoginDt; }
    public Date getRegDt() { return regDt; }
    public void setRegDt(Date regDt) { this.regDt = regDt; }
}
