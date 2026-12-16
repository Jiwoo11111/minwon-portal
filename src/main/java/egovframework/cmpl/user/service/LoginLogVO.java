package egovframework.cmpl.user.service;

import java.io.Serializable;
import java.util.Date;

public class LoginLogVO implements Serializable {

    private static final long serialVersionUID = 1L;

    private long logId;
    private String userId;
    private String loginIp;
    private Date loginDt;
    private String successYn;
    private String failReason;

    public LoginLogVO() {}

    public LoginLogVO(String userId, String loginIp, String successYn, String failReason) {
        this.userId = userId;
        this.loginIp = loginIp;
        this.successYn = successYn;
        this.failReason = failReason;
    }

    public long getLogId() { return logId; }
    public void setLogId(long logId) { this.logId = logId; }
    public String getUserId() { return userId; }
    public void setUserId(String userId) { this.userId = userId; }
    public String getLoginIp() { return loginIp; }
    public void setLoginIp(String loginIp) { this.loginIp = loginIp; }
    public Date getLoginDt() { return loginDt; }
    public void setLoginDt(Date loginDt) { this.loginDt = loginDt; }
    public String getSuccessYn() { return successYn; }
    public void setSuccessYn(String successYn) { this.successYn = successYn; }
    public String getFailReason() { return failReason; }
    public void setFailReason(String failReason) { this.failReason = failReason; }
}
